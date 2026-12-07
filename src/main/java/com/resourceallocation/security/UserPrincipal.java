package com.resourceallocation.security;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

@Getter
@RequiredArgsConstructor
public class UserPrincipal implements UserDetails {

    private final Long userId;

    private final String username;

    private final String password;

    private final boolean active;

    private final Collection<? extends GrantedAuthority> authorities;

    @Override
    public boolean isEnabled() {

        return active;
    }
}