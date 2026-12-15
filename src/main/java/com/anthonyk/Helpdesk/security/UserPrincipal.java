package com.anthonyk.Helpdesk.security;

import org.springframework.security.core.userdetails.UserDetails;

import com.anthonyk.Helpdesk.user.model.User;
import com.anthonyk.Helpdesk.user.model.Role;

import java.util.List;

import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

public class UserPrincipal implements UserDetails, CredentialsContainer {

    private final Long id;
    private final String email;
    private String passwordHash;
    private final List<GrantedAuthority> authorities;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.passwordHash = user.getPasswordHash();

        Role role = user.getRole();
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + role.name());
        this.authorities = List.of(authority);

    }

    public long getId() {
        return id;
    }

    @Override
    public void eraseCredentials() {
        this.passwordHash = null;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public List<GrantedAuthority> getAuthorities() {
        return authorities;
    }

}
