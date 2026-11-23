package com.xingtu.workshop.security;

import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class LoginUser implements UserDetails {
    private final Integer workerId;
    private final String workNo;
    private final String name;
    private final String password;
    private final boolean admin;
    private final boolean enabled;

    public LoginUser(Integer workerId, String workNo, String name, String password, boolean admin, boolean enabled) {
        this.workerId = workerId;
        this.workNo = workNo;
        this.name = name;
        this.password = password;
        this.admin = admin;
        this.enabled = enabled;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return admin
                ? List.of(new SimpleGrantedAuthority("ROLE_ADMIN"), new SimpleGrantedAuthority("ROLE_WORKER"))
                : List.of(new SimpleGrantedAuthority("ROLE_WORKER"));
    }

    @Override
    public String getUsername() {
        return workNo;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
