package com.anthonyk.Helpdesk.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.times;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import com.anthonyk.Helpdesk.user.model.Role;
import com.anthonyk.Helpdesk.user.model.User;
import com.anthonyk.Helpdesk.user.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthenticationManagerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    private static final String EMAIL = "test@mail.com";
    private static final String RAW_PASSWORD = "Password1!";

    private PasswordEncoder passwordEncoder;
    private AuthenticationManager authenticationManager;
    private String encodedPassword;
    private User user;

    @BeforeEach
    void setUp() {
        SecurityConfig securityConfig = new SecurityConfig();

        passwordEncoder = securityConfig.passwordEncoder();

        authenticationManager = securityConfig.authenticationManager(
                userDetailsService, passwordEncoder);

        encodedPassword = passwordEncoder.encode(RAW_PASSWORD);

        user = new User(
                "TestUser",
                EMAIL,
                encodedPassword,
                "John",
                "Smith");

        ReflectionTestUtils.setField(user, "id", 1L);
    }

    // Successful authentication

    @Test
    void authenticate_shouldSucceedWithValidCredentials() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication unauthenticatedObject = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        Authentication authenticatedObject = authenticationManager.authenticate(unauthenticatedObject);

        assertThat(authenticatedObject.isAuthenticated()).isTrue();

        assertThat(authenticatedObject.getPrincipal())
                .isInstanceOf(UserPrincipal.class);

        UserPrincipal principal = (UserPrincipal) authenticatedObject.getPrincipal();

        assertThat(principal.getId()).isEqualTo(1L);
        assertThat(principal.getUsername()).isEqualTo(EMAIL);

        assertThat(authenticatedObject.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_USER");

        verify(userRepository).findByEmail(EMAIL);
    }

    // Failed authentication

    @Test
    void authenticate_shouldRejectInvalidPassword() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, "IncorrectPassword1!");

        assertThatThrownBy(() -> authenticationManager.authenticate(request))
                .isInstanceOf(BadCredentialsException.class);

        verify(userRepository).findByEmail(EMAIL);
    }

    @Test
    void authenticate_shouldRejectUnknownEmail() {

        String unknownEmail = "unknown@mail.com";

        when(userRepository.findByEmail(unknownEmail))
                .thenReturn(Optional.empty());

        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(
                unknownEmail, RAW_PASSWORD);

        assertThatThrownBy(() -> authenticationManager.authenticate(request))
                .isInstanceOf(BadCredentialsException.class);

        verify(userRepository).findByEmail(unknownEmail);
    }

    // Authorities

    @ParameterizedTest
    @EnumSource(Role.class)
    void authenticate_shouldPreserveAssignedRole(Role role) {

        user.changeRole(role);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        Authentication result = authenticationManager.authenticate(request);

        assertThat(result.isAuthenticated()).isTrue();

        assertThat(result.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .filteredOn(authority -> authority.startsWith("ROLE_"))
                .containsExactly("ROLE_" + role.name());

        UserPrincipal principal = (UserPrincipal) result.getPrincipal();

        assertThat(principal.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_" + role.name());
    }

    // Credential erasure

    @Test
    void authenticate_shouldEraseAuthenticationCredentials() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        Authentication result = authenticationManager.authenticate(request);

        assertThat(result.getCredentials()).isNull();
    }

    @Test
    void authenticate_shouldErasePrincipalCredentials() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        Authentication result = authenticationManager.authenticate(request);

        UserPrincipal principal = (UserPrincipal) result.getPrincipal();

        assertThat(principal.getPassword()).isNull();
    }

    @Test
    void authenticate_shouldNotModifyOriginalUserPasswordHash() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication request = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        authenticationManager.authenticate(request);

        assertThat(user.getPasswordHash())
                .isEqualTo(encodedPassword);
    }

    // Repeated authentication

    @Test
    void authenticate_shouldSupportRepeatedAuthentication() {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(user));

        Authentication firstRequest = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        Authentication firstResult = authenticationManager.authenticate(firstRequest);

        Authentication secondRequest = UsernamePasswordAuthenticationToken.unauthenticated(
                EMAIL, RAW_PASSWORD);

        Authentication secondResult = authenticationManager.authenticate(secondRequest);

        assertThat(firstResult.isAuthenticated()).isTrue();
        assertThat(secondResult.isAuthenticated()).isTrue();

        assertThat(firstResult.getPrincipal())
                .isNotSameAs(secondResult.getPrincipal());

        assertThat(firstResult.getCredentials()).isNull();
        assertThat(secondResult.getCredentials()).isNull();

        assertThat(user.getPasswordHash())
                .isEqualTo(encodedPassword);

        verify(userRepository, times(2)).findByEmail(EMAIL);
    }
}