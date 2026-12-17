package com.anthonyk.Helpdesk.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.test.util.ReflectionTestUtils;

import com.anthonyk.Helpdesk.user.model.Role;
import com.anthonyk.Helpdesk.user.model.User;
import com.anthonyk.Helpdesk.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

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

    // Successful retrieval

    @Test
    void loadUserByUsername_shouldReturnUserPrincipalWhenUserExists() {

        when(userRepository.findByEmail("test@mail.com"))
                .thenReturn(Optional.of(user));

        UserDetails result = userDetailsService.loadUserByUsername("test@mail.com");

        assertThat(result).isInstanceOf(UserPrincipal.class);

        verify(userRepository).findByEmail("test@mail.com");
    }

    @Test
    void loadUserByUsername_shouldReturnCorrectUserDetails() {

        user.changeRole(Role.TECHNICIAN);

        when(userRepository.findByEmail("test@mail.com"))
                .thenReturn(Optional.of(user));

        UserDetails result = userDetailsService.loadUserByUsername("test@mail.com");

        assertThat(result).isInstanceOfSatisfying(
                UserPrincipal.class, principal -> {

                    assertThat(principal.getId()).isEqualTo(1L);

                    assertThat(principal.getUsername())
                            .isEqualTo("test@mail.com"); 

                    assertThat(principal.getPassword())
                            .isEqualTo("mockedPasswordHash");

                    assertThat(principal.getAuthorities())
                            .extracting(GrantedAuthority::getAuthority)
                            .containsExactly("ROLE_TECHNICIAN");
                });

        verify(userRepository).findByEmail("test@mail.com");
    }

    // Unsuccessful retrieval

    @Test
    void loadUserByUsername_shouldThrowExceptionWhenUserDoesNotExist() {

        when(userRepository.findByEmail("unknown@mail.com"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("unknown@mail.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Credentials are incorrect");

        verify(userRepository).findByEmail("unknown@mail.com");
    }

    // Repository failures

    @Test
    void loadUserByUsername_shouldPropagateUnexpectedRepositoryException() {

        DataAccessResourceFailureException exception = new DataAccessResourceFailureException(
                "Database connection failed");

        when(userRepository.findByEmail("test@mail.com"))
                .thenThrow(exception);

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("test@mail.com"))
                .isSameAs(exception);

        verify(userRepository).findByEmail("test@mail.com");
    }

    // Principal independence

    @Test
    void loadUserByUsername_shouldReturnIndependentPrincipalInstances() {

        when(userRepository.findByEmail("test@mail.com"))
                .thenReturn(Optional.of(user));

        UserPrincipal firstPrincipal = (UserPrincipal) userDetailsService.loadUserByUsername("test@mail.com");

        firstPrincipal.eraseCredentials();

        UserPrincipal secondPrincipal = (UserPrincipal) userDetailsService.loadUserByUsername("test@mail.com");

        assertThat(firstPrincipal).isNotSameAs(secondPrincipal);
        assertThat(firstPrincipal.getPassword()).isNull();

        assertThat(secondPrincipal.getPassword())
                .isEqualTo("mockedPasswordHash");
    }
}