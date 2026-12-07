package com.anthonyk.Helpdesk.user.dto;

import jakarta.validation.constraints.NotBlank;

public record ChangePasswordRequestDTO(

        @NotBlank(message = "Current password must not be blank") String currentPassword,

        @NotBlank(message = "New password must not be blank") String newPassword

) {

    // Override the default toString to prevent password exposure.
    @Override
    public String toString() {
        return "ChangePasswordRequestDTO[currentPassword=****, newPassword=****]";
    }
}