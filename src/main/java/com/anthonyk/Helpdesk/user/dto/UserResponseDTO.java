package com.anthonyk.Helpdesk.user.dto;

import com.anthonyk.Helpdesk.user.model.Role;

public record UserResponseDTO(

        Long id,
        String userName,
        String email,
        String firstName,
        String lastName,
        Role role) {

}
