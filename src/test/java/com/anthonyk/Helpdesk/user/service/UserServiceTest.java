package com.anthonyk.Helpdesk.user.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.same;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.anthonyk.Helpdesk.exception.DuplicateUserException;
import com.anthonyk.Helpdesk.exception.InvalidPasswordException;
import com.anthonyk.Helpdesk.exception.InvalidUserUpdateException;
import com.anthonyk.Helpdesk.exception.UserNotFoundException;
import com.anthonyk.Helpdesk.user.model.Role;
import com.anthonyk.Helpdesk.user.model.User;
import com.anthonyk.Helpdesk.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

        @Mock
        private UserRepository userRepository;

        @Mock
        private PasswordEncoder passwordEncoder;

        @InjectMocks
        private UserService userService;

        // Create user tests =======================================================

        @Test
        void createUser_shouldSaveUser() {

                when(passwordEncoder.encode("Password1!"))
                                .thenReturn("mockedPasswordHash");

                userService.createUser("Test", "Test@mail.com", "Password1!", "firstName", "lastName");
                ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
                verify(userRepository).save(captor.capture());
                User capturedUser = captor.getValue();

                assertNotNull(capturedUser);
                assertEquals("Test", capturedUser.getUserName());
                assertEquals("Test@mail.com", capturedUser.getEmail());
                assertEquals("mockedPasswordHash", capturedUser.getPasswordHash());
                assertEquals("firstName", capturedUser.getFirstName());
                assertEquals("lastName", capturedUser.getLastName());
                assertEquals(Role.USER, capturedUser.getRole());
        }

        @Test
        void createUser_shouldThrowWhenEmailAlreadyExists() {
                when(userRepository.existsByEmail("Test@mail.com"))
                                .thenReturn(true);

                assertThrows(DuplicateUserException.class,
                                () -> userService.createUser("Test", "Test@mail.com", "Password1!", "firstName",
                                                "lastName"));

                verify(userRepository).existsByEmail("Test@mail.com");
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void createUser_shouldThrowWhenUsernameAlreadyExists() {
                when(userRepository.existsByUserName("Test"))
                                .thenReturn(true);

                assertThrows(DuplicateUserException.class,
                                () -> userService.createUser("Test", "Test@mail.com", "Password1!", "firstName",
                                                "lastName"));

                verify(userRepository).existsByUserName("Test");
                verify(userRepository, never()).save(any(User.class));
        }

        // Value source represents invalid inputs (in order of): Too
        // short, missing uppercase, missing lowercase, missing number, missing special
        // character, and containing white space.
        // Null and empty source represents a null and empty string value.

        @ParameterizedTest
        @ValueSource(strings = { "Ab1!", "password1!", "PASSWORD1!", "Password!", "Password123", "Pass word1!" })
        @NullAndEmptySource
        void createUser_shouldRejectInvalidPassword(String password) {

                assertThrows(InvalidPasswordException.class,
                                () -> userService.createUser("Test", "Test@mail.com", password, "firstName",
                                                "lastName"));

                verify(userRepository, never()).save(any(User.class));
                verifyNoInteractions(passwordEncoder);
        }

        @ParameterizedTest
        @ValueSource(strings = { "Password1!", "8Length!", "Secure@Paswrd1", "!!!!!1Ii" })
        void createUser_shouldAcceptVaildPassword(String password) {
                when(passwordEncoder.encode(password))
                                .thenReturn("EncodedPassword");

                userService.createUser("Test", "Test@mail.com", password, "firstName", "lastName");

                verify(passwordEncoder).encode(password);
                verify(userRepository).save(any(User.class));
        }

        // Invalid password byte lengths for BCrypt's 72-Byts limit
        static Stream<String> invalidLengthPasswords() {
                return Stream.of(
                                ("Password1!" + "a".repeat(63)),
                                ("Password1!" + "a".repeat(100)),
                                ("Password1!" + "é".repeat(100)));
        }

        @ParameterizedTest
        @MethodSource("invalidLengthPasswords")
        void createUser_shouldRejectPasswordExceedingByteLimit(String password) {

                assertThrows(InvalidPasswordException.class,
                                () -> userService.createUser("Test", "Test@mail.com", password, "firstName",
                                                "lastName"));

                verify(userRepository, never()).save(any(User.class));
                verifyNoInteractions(passwordEncoder);
        }

        // Valid password byte lengths for BCrypt's 72-Byts limit
        static Stream<String> validLengthPasswords() {
                return Stream.of(
                                ("Password1!" + "a".repeat(61)),
                                ("Password1!" + "a".repeat(62)),
                                ("Password1!" + "é".repeat(31)));
        }

        @ParameterizedTest
        @MethodSource("validLengthPasswords")
        void createUser_shouldAcceptPasswordWithinByteLimit(String password) {
                when(passwordEncoder.encode(password))
                                .thenReturn("EncodedPassword");

                userService.createUser("Test", "Test@mail.com", password, "firstName", "lastName");

                verify(passwordEncoder).encode(password);
                verify(userRepository).save(any(User.class));
        }

        @Test
        void createUser_shouldReturnSavedUser() {
                User savedUser = new User(
                                "Test", "Test@mail.com", "EncodedPassword",
                                "firstName", "lastName");

                when(passwordEncoder.encode("Password1!"))
                                .thenReturn("EncodedPassword");

                when(userRepository.save(any(User.class)))
                                .thenReturn(savedUser);

                User result = userService.createUser(
                                "Test", "Test@mail.com", "Password1!",
                                "firstName", "lastName");

                assertSame(savedUser, result);
                verify(userRepository).save(any(User.class));
        }

        // Update user tests =======================================================

        @Test
        void updateUserInfo_shouldUpdateAllFields() {
                User user = new User(
                                "userName", "email", "pswhash1!",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                when(userRepository.save(same(user)))
                                .thenReturn(user);

                User result = userService.updateUserInfo(
                                1L, "newUserName", "newEmail@mail.com",
                                "newFirstName", "newLastName");

                assertSame(user, result);
                assertEquals("newUserName", result.getUserName());
                assertEquals("newEmail@mail.com", result.getEmail());
                assertEquals("newFirstName", result.getFirstName());
                assertEquals("newLastName", result.getLastName());
                assertEquals("pswhash1!", result.getPasswordHash());
                assertEquals(Role.USER, result.getRole());

                verify(userRepository).existsByUserName("newUserName");
                verify(userRepository).existsByEmail("newEmail@mail.com");
                verify(userRepository).save(same(user));
        }

        @ParameterizedTest
        @CsvSource({
                        "1, newUserName,,,",
                        "1,,newEmail@mail.com,,",
                        "1,,,newFirstName,",
                        "1,,,,newLastName"
        })
        void updateUserInfo_shouldUpdateIndividualFields(Long id, String userName, String email, String firstName,
                        String lastName) {

                User user = new User(
                                "userName", "email", "pswhash1!", "firstName", "lastName");

                when(userRepository.findById(id))
                                .thenReturn(Optional.of(user));

                String expectedUserName = userName != null ? userName : "userName";
                String expectedEmail = email != null ? email : "email";
                String expectedFirstName = firstName != null ? firstName : "firstName";
                String expectedLastName = lastName != null ? lastName : "lastName";

                userService.updateUserInfo(id, userName, email, firstName, lastName);

                assertEquals(expectedUserName, user.getUserName());
                assertEquals(expectedEmail, user.getEmail());
                assertEquals(expectedFirstName, user.getFirstName());
                assertEquals(expectedLastName, user.getLastName());

                assertEquals("pswhash1!", user.getPasswordHash());
                assertEquals(Role.USER, user.getRole());

                verify(userRepository).save(same(user));
        }

        @ParameterizedTest
        @CsvSource({
                        "1, userName,,,",
                        "1,,email,,"
        })
        void updateUserInfo_shouldAcceptUnchangedUniqueFields(Long id, String userName, String email, String firstName,
                        String lastName) {

                User user = new User(
                                "userName", "email", "pswhash1!", "firstName", "lastName");

                when(userRepository.findById(id))
                                .thenReturn(Optional.of(user));

                assertDoesNotThrow(() -> userService.updateUserInfo(id, userName, email, firstName, lastName));

                assertEquals("userName", user.getUserName());
                assertEquals("email", user.getEmail());

                verify(userRepository, never()).existsByUserName(any());
                verify(userRepository, never()).existsByEmail(any());
                verify(userRepository).save(same(user));
        }

        @Test
        void updateUserInfo_shouldThrowWhenAllFieldsAreNull() {
                assertThrows(InvalidUserUpdateException.class,
                                () -> userService.updateUserInfo(
                                                1L, null, null, null, null));

                verifyNoInteractions(userRepository);
                verifyNoInteractions(passwordEncoder);
        }

        @Test
        void updateUserInfo_shouldThrowWhenUserNotFound() {
                when(userRepository.findById(1L))
                                .thenReturn(Optional.empty());

                assertThrows(UserNotFoundException.class,
                                () -> userService.updateUserInfo(
                                                1L, "newUserName", null, null, null));

                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void updateUserInfo_shouldThrowWhenUsernameAlreadyExists() {
                User user = new User(
                                "userName", "email", "pswhash1!",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                when(userRepository.existsByUserName("takenUserName"))
                                .thenReturn(true);

                assertThrows(DuplicateUserException.class,
                                () -> userService.updateUserInfo(
                                                1L, "takenUserName", null, null, null));

                assertEquals("userName", user.getUserName());

                verify(userRepository).existsByUserName("takenUserName");
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void updateUserInfo_shouldThrowWhenEmailAlreadyExists() {
                User user = new User(
                                "userName", "email", "pswhash1!",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                when(userRepository.existsByEmail("taken@mail.com"))
                                .thenReturn(true);

                assertThrows(DuplicateUserException.class,
                                () -> userService.updateUserInfo(
                                                1L, null, "taken@mail.com", null, null));

                assertEquals("email", user.getEmail());

                verify(userRepository).existsByEmail("taken@mail.com");
                verify(userRepository, never()).save(any(User.class));
        }

        // User retrieval tests =====================================================

        @Test
        void getUserById_shouldReturnUser() {
                User user = new User(
                                "userName", "email", "pswhash1!",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                User result = userService.getUserById(1L);

                assertSame(user, result);
                verify(userRepository).findById(1L);
        }

        @Test
        void getUserById_shouldThrowWhenUserNotFound() {
                when(userRepository.findById(1L))
                                .thenReturn(Optional.empty());

                assertThrows(UserNotFoundException.class,
                                () -> userService.getUserById(1L));

                verify(userRepository).findById(1L);
        }

        @Test
        void getUserByEmail_shouldReturnUser() {
                User user = new User(
                                "userName", "email", "pswhash1!",
                                "firstName", "lastName");

                when(userRepository.findByEmail("email"))
                                .thenReturn(Optional.of(user));

                User result = userService.getUserByEmail("email");

                assertSame(user, result);
                verify(userRepository).findByEmail("email");
        }

        @Test
        void getUserByEmail_shouldThrowWhenUserNotFound() {
                when(userRepository.findByEmail("email"))
                                .thenReturn(Optional.empty());

                assertThrows(UserNotFoundException.class,
                                () -> userService.getUserByEmail("email"));

                verify(userRepository).findByEmail("email");
        }

        // User password changing tests =====================================

        @Test
        void changeUserPassword_shouldUpdatePassword() {
                User user = new User(
                                "userName", "email", "originalPasswordHash",
                                "firstName", "lastName");

                User savedUser = new User(
                                "userName", "email", "newPasswordHash",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                when(passwordEncoder.matches(
                                "Password1!", "originalPasswordHash")).thenReturn(true);

                when(passwordEncoder.encode("NewPassword1!"))
                                .thenReturn("newPasswordHash");

                when(userRepository.save(same(user)))
                                .thenReturn(savedUser);

                User result = userService.changeUserPassword(
                                1L, "Password1!", "NewPassword1!");

                assertSame(savedUser, result);
                assertEquals("newPasswordHash", user.getPasswordHash());
                assertEquals("userName", user.getUserName());
                assertEquals("email", user.getEmail());
                assertEquals("firstName", user.getFirstName());
                assertEquals("lastName", user.getLastName());
                assertEquals(Role.USER, user.getRole());

                verify(passwordEncoder).matches(
                                "Password1!", "originalPasswordHash");

                verify(passwordEncoder).encode("NewPassword1!");
                verify(userRepository).save(same(user));
        }

        @Test
        void changeUserPassword_shouldThrowWhenUserNotFound() {
                when(userRepository.findById(1L))
                                .thenReturn(Optional.empty());

                assertThrows(UserNotFoundException.class,
                                () -> userService.changeUserPassword(
                                                1L, "Password1!", "NewPassword1!"));

                verifyNoInteractions(passwordEncoder);
                verify(userRepository, never()).save(any(User.class));
        }

        @Test
        void changeUserPassword_shouldThrowWhenCurrentPasswordIsIncorrect() {
                User user = new User(
                                "userName", "email", "originalPasswordHash",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                when(passwordEncoder.matches(
                                "WrongPassword1!", "originalPasswordHash")).thenReturn(false);

                assertThrows(InvalidPasswordException.class,
                                () -> userService.changeUserPassword(
                                                1L, "WrongPassword1!", "NewPassword1!"));

                assertEquals("originalPasswordHash", user.getPasswordHash());

                verify(passwordEncoder).matches(
                                "WrongPassword1!", "originalPasswordHash");

                verify(passwordEncoder, never()).encode(any());
                verify(userRepository, never()).save(any(User.class));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {
                        "Ab1!",
                        "password1!",
                        "PASSWORD1!",
                        "Password!",
                        "Password123",
                        "Pass word1!"
        })
        @MethodSource("invalidLengthPasswords")
        void changeUserPassword_shouldRejectInvalidNewPassword(
                        String newPassword) {

                User user = new User(
                                "userName", "email", "originalPasswordHash",
                                "firstName", "lastName");

                when(userRepository.findById(1L))
                                .thenReturn(Optional.of(user));

                when(passwordEncoder.matches(
                                "Password1!", "originalPasswordHash")).thenReturn(true);

                assertThrows(InvalidPasswordException.class,
                                () -> userService.changeUserPassword(
                                                1L, "Password1!", newPassword));

                assertEquals("originalPasswordHash", user.getPasswordHash());

                verify(passwordEncoder).matches(
                                "Password1!", "originalPasswordHash");

                verify(passwordEncoder, never()).encode(any());
                verify(userRepository, never()).save(any(User.class));
        }
}