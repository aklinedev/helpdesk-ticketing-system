package com.anthonyk.Helpdesk.user.dto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.NotBlank;

class ChangePasswordRequestDTOTest {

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

    // Helper

    private void assertBlankViolation(
            ChangePasswordRequestDTO request, String field) {

        Set<ConstraintViolation<ChangePasswordRequestDTO>> violations = validator.validate(request);

        assertThat(violations)
                .extracting(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getConstraintDescriptor()
                                .getAnnotation().annotationType())
                .contains(tuple(field, NotBlank.class));
    }

    // Valid request tests

    @ParameterizedTest
    @CsvSource({
            "Password1!, NewPassword1!",
            "SecurePassword123!, AnotherPassword123!",
            "abc, xyz",
            "a, b"
    })
    void changePasswordRequest_shouldAcceptNonBlankPasswords(
            String currentPassword, String newPassword) {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                currentPassword, newPassword);

        assertThat(validator.validate(request)).isEmpty();
    }

    // Invalid current password tests

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n", "\t \n" })
    void changePasswordRequest_shouldRejectBlankOrNullCurrentPassword(
            String currentPassword) {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                currentPassword, "NewPassword1!");

        assertBlankViolation(request, "currentPassword");
    }

    // Invalid new password tests

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = { " ", "   ", "\t", "\n", "\t \n" })
    void changePasswordRequest_shouldRejectBlankOrNullNewPassword(
            String newPassword) {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                "Password1!", newPassword);

        assertBlankViolation(request, "newPassword");
    }

    // Multiple violations

    @Test
    void changePasswordRequest_shouldRejectBothPasswordsWhenNull() {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(null, null);

        assertThat(validator.validate(request))
                .extracting(
                        v -> v.getPropertyPath().toString(),
                        v -> v.getConstraintDescriptor()
                                .getAnnotation().annotationType())
                .containsExactlyInAnyOrder(
                        tuple("currentPassword", NotBlank.class),
                        tuple("newPassword", NotBlank.class));
    }

    // Security tests

    @Test
    void changePasswordRequest_shouldNotExposePasswordsFromToString() {

        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO(
                "OriginalPassword123!",
                "ReplacementPassword456!");

        assertThat(request.toString())
                .doesNotContain(
                        "OriginalPassword123!",
                        "ReplacementPassword456!")
                .contains(
                        "currentPassword=****",
                        "newPassword=****");
    }
}