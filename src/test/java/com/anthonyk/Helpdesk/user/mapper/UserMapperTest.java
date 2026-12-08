package com.anthonyk.Helpdesk.user.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.test.util.ReflectionTestUtils;

import com.anthonyk.Helpdesk.user.dto.UserResponseDTO;
import com.anthonyk.Helpdesk.user.model.Role;
import com.anthonyk.Helpdesk.user.model.User;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class UserMapperTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void mapToResponseDTO_shouldMapAllFields() {

        User user = new User(
                "TestUser",
                "test@mail.com",
                "mockedPasswordHash",
                "John",
                "Smith");

        ReflectionTestUtils.setField(user, "id", 1L);

        UserResponseDTO response = UserMapper.mapToResponseDTO(user);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.userName()).isEqualTo("TestUser");
        assertThat(response.email()).isEqualTo("test@mail.com");
        assertThat(response.firstName()).isEqualTo("John");
        assertThat(response.lastName()).isEqualTo("Smith");
        assertThat(response.role()).isEqualTo(Role.USER);
    }

    @ParameterizedTest
    @EnumSource(Role.class)
    void mapToResponseDTO_shouldPreserveUserRole(Role role) {

        User user = new User(
                "TestUser",
                "test@mail.com",
                "mockedPasswordHash",
                "John",
                "Smith");

        user.changeRole(role);

        UserResponseDTO response = UserMapper.mapToResponseDTO(user);

        assertThat(response.role()).isEqualTo(role);
    }

    @Test
    void mapToResponseDTO_shouldNotExposeSensitiveFieldsInJson() {

        User user = new User(
                "TestUser",
                "test@mail.com",
                "mockedPasswordHash",
                "John",
                "Smith");

        ReflectionTestUtils.setField(user, "id", 1L);

        UserResponseDTO response = UserMapper.mapToResponseDTO(user);

        String json = jsonMapper.writeValueAsString(response);
        JsonNode actual = jsonMapper.readTree(json);

        JsonNode expected = jsonMapper.readTree("""
                {
                    "id": 1,
                    "userName": "TestUser",
                    "email": "test@mail.com",
                    "firstName": "John",
                    "lastName": "Smith",
                    "role": "USER"
                }
                """);

        assertThat(actual).isEqualTo(expected);
        assertThat(json).doesNotContain("mockedPasswordHash");
    }
}