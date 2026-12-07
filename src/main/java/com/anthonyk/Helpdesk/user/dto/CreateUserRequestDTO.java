package com.anthonyk.Helpdesk.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequestDTO(
        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username contains invalid characters") @NotBlank(message = "Username must not be blank") @Size(min = 3, max = 30, message = "Username must be 3 - 30 characters") String userName,

        @NotBlank(message = "Email must not be blank") @Email @Size(max = 200, message = "Email must be 200 characters or fewer") String email,

        @NotBlank(message = "Password must not be blank") String password,

        @NotBlank(message = "First name must not be blank") @Size(max = 100, message = "First name must be 100 characters or fewer") String firstName,

        @NotBlank(message = "Last name must not be blank") @Size(max = 100, message = "Last name must be 100 characters or fewer") String lastName) {

            // Override the default toString to prevent password exposure.
    @Override
    public String toString() {
        return "CreateUserRequestDTO[userName=%s, email=%s, password=****, firstName=%s, lastName=%s]"
                .formatted(userName, email, firstName, lastName);
    }
}