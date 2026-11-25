package com.anthonyk.Helpdesk.user.service;

import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.anthonyk.Helpdesk.exception.DuplicateUserException;
import com.anthonyk.Helpdesk.exception.InvalidPasswordException;
import com.anthonyk.Helpdesk.exception.InvalidUserUpdateException;
import com.anthonyk.Helpdesk.exception.UserNotFoundException;
import com.anthonyk.Helpdesk.user.model.User;
import com.anthonyk.Helpdesk.user.repository.UserRepository;

@Service 
public class UserService {
    
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*])\\S+$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Helpers

    private User getUserOrThrow(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User not found"));
    }

    private void verifyPassword(User user, String password) {
        if(!passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new InvalidPasswordException("Current password is incorrect.");
        }
    }

    private void validatePassword(String password) {
        if(password == null || password.length() < 8) {
            throw new InvalidPasswordException("Password must be at least 8 characters long.");
        }
        if(password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new InvalidPasswordException("Password must not exceed 72 bytes.");
        }
        if(!PASSWORD_PATTERN.matcher(password).matches()) {
            throw new InvalidPasswordException( "Password must contain at least one uppercase letter, " + "one lowercase letter, one number, and one special character " + "(!@#$%^&*), and must not contain whitespace.");
        }
    }

    public User createUser(String userName, String email, String password, String firstName, String lastName) {
        if(userRepository.existsByEmail(email)) { 
            throw new DuplicateUserException("User with email already exists.");
        }
        if(userRepository.existsByUserName(userName)) {
            throw new DuplicateUserException("User name is taken, please try again.");
        }
        validatePassword(password);
        String passwordHash = passwordEncoder.encode(password);
        User user = new User(userName, email, passwordHash, firstName, lastName);
        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return getUserOrThrow(id);
    }

    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
        .orElseThrow(() -> new UserNotFoundException(("User not found")));
    }

    // Updating
    
    @Transactional
    public User updateUserInfo(Long id, String userName, String email,  String firstName, String lastName) {
        if(userName == null && email == null && firstName == null && lastName == null) {
            throw new InvalidUserUpdateException("At least one field must be provided");
        }
        User user = getUserOrThrow(id);
        
        if(userName != null && !userName.equals(user.getUserName())) {
            if(userRepository.existsByUserName(userName)){
                throw new DuplicateUserException("User name already in use");
            }
            user.setUserName(userName);

        }

        if(email != null && !email.equals(user.getEmail())) {
            if(userRepository.existsByEmail(email)) {
                throw new DuplicateUserException("Email is already in use");
            }
            user.setEmail(email);
        }

        if(firstName != null) {
            user.setFirstName(firstName);
        }

        if(lastName != null) {
            user.setLastName(lastName);
        }

        return userRepository.save(user);
    }

    @Transactional
    public User changeUserPassword(Long id, String currentPassword, String newPassword) {
        User user = getUserOrThrow(id);
        verifyPassword(user, currentPassword);
        validatePassword(newPassword);
        user.changePasswordHash(passwordEncoder.encode(newPassword));
        return userRepository.save(user);
    }

    // TODO: Implement administrator-only user listing.

    // TODO: Implement authorized role changes and administrator protection.

    // TODO: Implement user deletion and account ownership rules.

}
