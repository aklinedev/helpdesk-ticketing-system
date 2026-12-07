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
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EmptySource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

class UpdateUserRequestDTOTest {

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
            UpdateUserRequestDTO request,
            String field,
            Class<? extends Annotation> constraint) {

        Set<ConstraintViolation<UpdateUserRequestDTO>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getConstraintDescriptor()
                                .getAnnotation().annotationType())
                .contains(tuple(field, constraint));
    }

    // General validation tests

    @Test
    void updateUserRequest_shouldAcceptAllNullFields() {
        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, null, null, null);

        // Rejecting an all-null update is handled by UserService.
        assertThat(validator.validate(request)).isEmpty();
    }

    @Test
    void updateUserRequest_shouldAcceptAllValidFields() {
        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                "newUsername", "newEmail@mail.com",
                "NewFirstname", "NewLastname");

        assertThat(validator.validate(request)).isEmpty();
    }

    @ParameterizedTest
    @CsvSource(value = {
            "newUsername, NULL, NULL, NULL",
            "NULL, newEmail@mail.com, NULL, NULL",
            "NULL, NULL, NewFirstname, NULL",
            "NULL, NULL, NULL, NewLastname"
    }, nullValues = "NULL")
    void updateUserRequest_shouldAcceptIndividualFields(
            String username, String email,
            String firstName, String lastName) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                username, email, firstName, lastName);

        assertThat(validator.validate(request)).isEmpty();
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
    void updateUserRequest_shouldRejectInvalidUsernameCharacters(
            String username) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                username, null, null, null);

        assertViolation(request, "userName", Pattern.class);
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n" })
    void updateUserRequest_shouldRejectBlankUsername(String username) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                username, null, null, null);

        assertViolation(request, "userName", Pattern.class);
    }

    // Invalid email tests

    @ParameterizedTest
    @ValueSource(strings = {
            "notAnEmail",
            "test@",
            "@mail.com",
            "test@@mail.com",
            "test user@mail.com",
            "test@mail..com"
    })
    void updateUserRequest_shouldRejectInvalidEmailFormat(String email) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, email, null, null);

        assertViolation(request, "email", Email.class);
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n", "\u00A0" })
    void updateUserRequest_shouldRejectBlankEmail(String email) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, email, null, null);

        assertViolation(request, "email", Pattern.class);
    }

    // Invalid name tests

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n", "\u00A0" })
    void updateUserRequest_shouldRejectBlankFirstName(String firstName) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, null, firstName, null);

        assertViolation(request, "firstName", Pattern.class);
    }

    @ParameterizedTest
    @EmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n", "\u00A0" })
    void updateUserRequest_shouldRejectBlankLastName(String lastName) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, null, null, lastName);

        assertViolation(request, "lastName", Pattern.class);
    }

    // Invalid field length tests

    static Stream<Arguments> invalidFieldLengths() {
        return Stream.of(
                // Username below minimum length
                Arguments.of(
                        new UpdateUserRequestDTO(
                                "ab", null, null, null),
                        "userName"),

                // Username above maximum length
                Arguments.of(
                        new UpdateUserRequestDTO(
                                "a".repeat(31), null, null, null),
                        "userName"),

                // Email above maximum length (201 characters)
                Arguments.of(
                        new UpdateUserRequestDTO(
                                null,
                                "a".repeat(64) + "@"
                                        + "b".repeat(63) + "."
                                        + "c".repeat(63) + ".abcd.com",
                                null, null),
                        "email"),

                // First name above maximum length
                Arguments.of(
                        new UpdateUserRequestDTO(
                                null, null, "a".repeat(101), null),
                        "firstName"),

                // Last name above maximum length
                Arguments.of(
                        new UpdateUserRequestDTO(
                                null, null, null, "a".repeat(101)),
                        "lastName"));
    }

    @ParameterizedTest
    @MethodSource("invalidFieldLengths")
    void updateUserRequest_shouldRejectInvalidFieldLength(
            UpdateUserRequestDTO request, String field) {

        assertViolation(request, field, Size.class);
    }

    // Valid username tests

    @ParameterizedTest
    @ValueSource(strings = {
            "Validdd123",
            "Validdd_d",
            "Validdd.d",
            "Validdd-d",
            "12345",
            "ABC"
    })
    void updateUserRequest_shouldAcceptValidUsername(String username) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                username, null, null, null);

        assertThat(validator.validate(request)).isEmpty();
    }

    // Valid email tests

    @ParameterizedTest
    @ValueSource(strings = {
            "test@mail.com",
            "first.last@mail.com",
            "test123@mail.com",
            "test+helpdesk@mail.com",
            "test@support.example.com",
            "TEST@MAIL.COM"
    })
    void updateUserRequest_shouldAcceptValidEmail(String email) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, email, null, null);

        assertThat(validator.validate(request)).isEmpty();
    }

    // Valid name tests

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
    void updateUserRequest_shouldAcceptValidFirstName(String firstName) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, null, firstName, null);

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
    void updateUserRequest_shouldAcceptValidLastName(String lastName) {

        UpdateUserRequestDTO request = new UpdateUserRequestDTO(
                null, null, null, lastName);

        assertThat(validator.validate(request)).isEmpty();
    }

    // Valid field length boundary tests

    static Stream<UpdateUserRequestDTO> validFieldLengths() {
        return Stream.of(
                // Minimum username length
                new UpdateUserRequestDTO(
                        "a".repeat(3), null, null, null),

                // Just below maximum username length
                new UpdateUserRequestDTO(
                        "a".repeat(29), null, null, null),

                // Maximum username length
                new UpdateUserRequestDTO(
                        "a".repeat(30), null, null, null),

                // Email with 199 characters
                new UpdateUserRequestDTO(
                        null,
                        "a".repeat(64) + "@"
                                + "b".repeat(63) + "."
                                + "c".repeat(63) + ".ab.com",
                        null, null),

                // Email with 200 characters
                new UpdateUserRequestDTO(
                        null,
                        "a".repeat(64) + "@"
                                + "b".repeat(63) + "."
                                + "c".repeat(63) + ".abc.com",
                        null, null),

                // First name length boundaries
                new UpdateUserRequestDTO(
                        null, null, "a".repeat(99), null),

                new UpdateUserRequestDTO(
                        null, null, "a".repeat(100), null),

                // Last name length boundaries
                new UpdateUserRequestDTO(
                        null, null, null, "a".repeat(99)),

                new UpdateUserRequestDTO(
                        null, null, null, "a".repeat(100)));
    }

    @ParameterizedTest
    @MethodSource("validFieldLengths")
    void updateUserRequest_shouldAcceptValidFieldLength(
            UpdateUserRequestDTO request) {

        assertThat(validator.validate(request)).isEmpty();
    }
}