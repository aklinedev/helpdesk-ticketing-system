package com.anthonyk.Helpdesk.user.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.lang.annotation.Annotation;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

class CreateUserRequestDTOTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    // Helpers

    private void assertViolation(
            CreateUserRequestDTO request,
            String field,
            Class<? extends Annotation> constraint) {

        Set<ConstraintViolation<CreateUserRequestDTO>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getConstraintDescriptor()
                                .getAnnotation().annotationType())
                .contains(tuple(field, constraint));
    }

    // General and security tests

    @Test
    void createUserRequest_shouldAcceptValidRequest() {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                "Firstname", "Lastname");

        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void createUserRequest_shouldNotExposePasswordFromToString() {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                "Firstname", "Lastname");

        assertThat(request.toString())
                .doesNotContain("Password1!")
                .contains("password=****");
    }

    // Invalid username tests

    @ParameterizedTest
    @ValueSource(strings = {
            "User Name",
            "User@Name",
            "User!Name",
            "User#Name",
            "User/Name",
            "User\tName"
    })
    void createUserRequest_shouldRejectInvalidUsernameCharacters(String username) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                username, "email@email.com", "Password1!",
                "Firstname", "Lastname");

        assertViolation(request, "userName", Pattern.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n" })
    void createUserRequest_shouldRejectBlankOrNullUsername(String username) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                username, "email@email.com", "Password1!",
                "Firstname", "Lastname");

        assertViolation(request, "userName", NotBlank.class);
    }

    static Stream<String> invalidUsernameLengths() {
        return Stream.of(
                "ab",
                "a".repeat(31),
                "a".repeat(100));
    }

    @ParameterizedTest
    @MethodSource("invalidUsernameLengths")
    void createUserRequest_shouldRejectInvalidUsernameLength(String username) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                username, "email@email.com", "Password1!",
                "Firstname", "Lastname");

        assertViolation(request, "userName", Size.class);
    }

    // Invalid email tests

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n" })
    void createUserRequest_shouldRejectBlankOrNullEmail(String email) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", email, "Password1!",
                "Firstname", "Lastname");

        assertViolation(request, "email", NotBlank.class);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "notAnEmail",
            "test@",
            "@mail.com",
            "test@@mail.com",
            "test user@mail.com",
            "test@mail..com"
    })
    void createUserRequest_shouldRejectInvalidEmailFormat(String email) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", email, "Password1!",
                "Firstname", "Lastname");

        assertViolation(request, "email", Email.class);
    }

    static Stream<String> invalidEmailLengths() {
        return Stream.of(
                // 201 characters
                "a".repeat(64) + "@" + "b".repeat(63)
                        + "." + "c".repeat(63) + ".abcd.com",

                // 202 characters
                "a".repeat(64) + "@" + "b".repeat(63)
                        + "." + "c".repeat(63) + ".abcde.com");
    }

    @ParameterizedTest
    @MethodSource("invalidEmailLengths")
    void createUserRequest_shouldRejectEmailExceedingMaxLength(String email) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", email, "Password1!",
                "Firstname", "Lastname");

        assertViolation(request, "email", Size.class);
    }

    // Invalid password tests

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n" })
    void createUserRequest_shouldRejectBlankOrNullPassword(String password) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", password,
                "Firstname", "Lastname");

        assertViolation(request, "password", NotBlank.class);
    }

    // Invalid first and last name tests

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n" })
    void createUserRequest_shouldRejectBlankOrNullFirstName(String firstName) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                firstName, "Lastname");

        assertViolation(request, "firstName", NotBlank.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n" })
    void createUserRequest_shouldRejectBlankOrNullLastName(String lastName) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                "Firstname", lastName);

        assertViolation(request, "lastName", NotBlank.class);
    }

    static Stream<String> invalidNameLengths() {
        return Stream.of(
                "a".repeat(101),
                "a".repeat(200));
    }

    @ParameterizedTest
    @MethodSource("invalidNameLengths")
    void createUserRequest_shouldRejectFirstNameExceedingMaxLength(String firstName) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                firstName, "Lastname");

        assertViolation(request, "firstName", Size.class);
    }

    @ParameterizedTest
    @MethodSource("invalidNameLengths")
    void createUserRequest_shouldRejectLastNameExceedingMaxLength(String lastName) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                "Firstname", lastName);

        assertViolation(request, "lastName", Size.class);
    }

    // Valid username tests

    static Stream<String> validUsernameLengths() {
        return Stream.of(
                "a".repeat(3),
                "a".repeat(29),
                "a".repeat(30));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Validdd123",
            "validdd_d",
            "validdd.d",
            "validdd-d",
            "12345",
            "ABC"
    })
    @MethodSource("validUsernameLengths")
    void createUserRequest_shouldAcceptValidUsername(String username) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                username, "email@email.com", "Password1!",
                "Firstname", "Lastname");

        assertThat(validator.validate(request)).isEmpty();
    }

    // Valid email tests

    static Stream<String> validEmailLengths() {
        return Stream.of(
                // 199 characters
                "a".repeat(64) + "@" + "b".repeat(63)
                        + "." + "c".repeat(63) + ".ab.com",

                // 200 characters
                "a".repeat(64) + "@" + "b".repeat(63)
                        + "." + "c".repeat(63) + ".abc.com");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "test@mail.com",
            "first.last@mail.com",
            "test123@mail.com",
            "test+helpdesk@mail.com",
            "test@support.example.com",
            "TEST@MAIL.COM"
    })
    @MethodSource("validEmailLengths")
    void createUserRequest_shouldAcceptValidEmail(String email) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", email, "Password1!",
                "Firstname", "Lastname");

        assertThat(validator.validate(request)).isEmpty();
    }

    // Valid password tests

    @ParameterizedTest
    @ValueSource(strings = {
            "Password1!",
            "SecurePassword123!",
            "abc"
    })
    void createUserRequest_shouldAcceptNonBlankPassword(String password) {
        // Detailed password requirements are enforced by UserService.
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", password,
                "Firstname", "Lastname");

        assertThat(validator.validate(request)).isEmpty();
    }

    // Valid first and last name tests

    static Stream<String> validNameLengths() {
        return Stream.of(
                "a".repeat(99),
                "a".repeat(100));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Anthony",
            "A",
            "Anne-Marie",
            "O'Connor",
            "Mary Jane",
            "José",
            "François",
            "李"
    })
    @MethodSource("validNameLengths")
    void createUserRequest_shouldAcceptValidFirstName(String firstName) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                firstName, "Lastname");

        assertThat(validator.validate(request)).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "Smith",
            "A",
            "Anne-Marie",
            "O'Connor",
            "Mary Jane",
            "José",
            "François",
            "李"
    })
    @MethodSource("validNameLengths")
    void createUserRequest_shouldAcceptValidLastName(String lastName) {
        CreateUserRequestDTO request = new CreateUserRequestDTO(
                "Username", "email@email.com", "Password1!",
                "Firstname", lastName);

        assertThat(validator.validate(request)).isEmpty();
    }
}