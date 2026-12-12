package org.my.expensetrackerapi.security;

import org.my.expensetrackerapi.entity.Role;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public record AuthenticatedUser(
        Long id,
        String username,
        String passwordHash,
        Role role

) implements UserDetails {

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return username;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean isAuditor() {
        return role == Role.AUDITOR;
    }

    public boolean isUser() {
        return role == Role.USER;
    }
}