package com.anthonyk.Helpdesk.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import com.anthonyk.Helpdesk.user.model.Role;
import com.anthonyk.Helpdesk.user.model.User;

class UserPrincipalTest {

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "TestUser",
                "test@mail.com",
                "mockedPasswordHash",
                "John",
                "Smith");

        ReflectionTestUtils.setField(user, "id", 1L);
    }

    // Identity

    @Test
    void userPrincipal_shouldExtractUserDetails() {

        UserPrincipal principal = new UserPrincipal(user);

        assertThat(principal.getId()).isEqualTo(1L);
        assertThat(principal.getUsername()).isEqualTo("test@mail.com");
        assertThat(principal.getPassword()).isEqualTo("mockedPasswordHash");
    }

    // Authorities

    @ParameterizedTest
    @EnumSource(Role.class)
    void userPrincipal_shouldContainOnlyAssignedAuthority(Role role) {

        user.changeRole(role);

        UserPrincipal principal = new UserPrincipal(user);

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_" + role.name());
    }

    @Test
    void userPrincipal_shouldPreventAuthorityModification() {

        UserPrincipal principal = new UserPrincipal(user);

        assertThatThrownBy(() -> principal.getAuthorities()
                .add(new SimpleGrantedAuthority("ROLE_ADMIN")))
                .isInstanceOf(UnsupportedOperationException.class);

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
    }

    // Credential erasure

    @Test
    void eraseCredentials_shouldRemovePasswordHash() {

        UserPrincipal principal = new UserPrincipal(user);

        principal.eraseCredentials();

        assertThat(principal.getPassword()).isNull();
    }

    @Test
    void eraseCredentials_shouldNotModifyOriginalUser() {

        UserPrincipal principal = new UserPrincipal(user);

        principal.eraseCredentials();

        assertThat(principal.getPassword()).isNull();
        assertThat(user.getPasswordHash()).isEqualTo("mockedPasswordHash");
    }

    @Test
    void eraseCredentials_shouldPreserveIdentityAndAuthorities() {

        UserPrincipal principal = new UserPrincipal(user);

        principal.eraseCredentials();

        assertThat(principal.getId()).isEqualTo(1L);
        assertThat(principal.getUsername()).isEqualTo("test@mail.com");

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
    }

    @Test
    void eraseCredentials_shouldSupportRepeatedCalls() {

        UserPrincipal principal = new UserPrincipal(user);

        principal.eraseCredentials();
        principal.eraseCredentials();

        assertThat(principal.getPassword()).isNull();
    }
}