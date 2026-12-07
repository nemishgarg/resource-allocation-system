package com.resourceallocation.security;

import com.resourceallocation.role.Role;
import com.resourceallocation.user.User;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public final class UserPrincipalMapper {

    private UserPrincipalMapper() {
    }

    public static UserPrincipal toPrincipal(User user) {

        List<SimpleGrantedAuthority> authorities = user.getRoles()
                .stream()
                .map(Role::getName)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .toList();

        return new UserPrincipal(

                user.getId(),

                user.getEmail(),

                user.getPasswordHash(),

                Boolean.TRUE.equals(user.getIsActive()),

                authorities);
    }
}