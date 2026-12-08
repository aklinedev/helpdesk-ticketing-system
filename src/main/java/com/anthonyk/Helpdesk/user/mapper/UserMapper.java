package com.anthonyk.Helpdesk.user.mapper;

import com.anthonyk.Helpdesk.user.dto.UserResponseDTO;
import com.anthonyk.Helpdesk.user.model.User;

public final class UserMapper {

    private UserMapper() {}

    public static UserResponseDTO mapToResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRole());
    }
}