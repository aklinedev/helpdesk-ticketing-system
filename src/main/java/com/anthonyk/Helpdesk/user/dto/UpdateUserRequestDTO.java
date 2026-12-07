package com.anthonyk.Helpdesk.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequestDTO(

        @Pattern(regexp = "^[a-zA-Z0-9._-]+$", message = "Username contains invalid characters") @Size(min = 3, max = 30, message = "Username must be 3 - 30 characters") String userName,

        @Email(message = "Email must be valid") @Pattern(regexp = "(?sU).*\\S.*", message = "Email must not be blank") @Size(max = 200, message = "Email must be 200 characters or fewer") String email,

        @Pattern(regexp = "(?sU).*\\S.*", message = "First name must not be blank") @Size(max = 100, message = "First name must be 100 characters or fewer") String firstName,

        @Pattern(regexp = "(?sU).*\\S.*", message = "Last name must not be blank") @Size(max = 100, message = "Last name must be 100 characters or fewer") String lastName

) {
}