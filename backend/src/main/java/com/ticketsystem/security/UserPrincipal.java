package com.ticketsystem.security;

import com.ticketsystem.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * EN: Spring Security UserDetails wrapper around our domain User entity. Exposes companyId
 *     so that every layer (controllers, services) can resolve the current tenant context
 *     directly from the SecurityContext without extra DB lookups.
 * TR: Domain User varlığını saran Spring Security UserDetails sarmalayıcısı. companyId'yi
 *     dışa açarak her katmanın (controller, service) ek DB sorgusuna gerek kalmadan
 *     SecurityContext üzerinden geçerli kiracı (tenant) bağlamını çözmesini sağlar.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final String role;
    private final Long companyId; // EN: null for SUPER_ADMIN / TR: SUPER_ADMIN için null
    private final String fullName;
    private final boolean active;

    public UserPrincipal(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.password = user.getPassword();
        this.role = user.getRole().name();
        this.companyId = user.getCompanyId();
        this.fullName = user.getFullName();
        this.active = user.isActive();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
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
        return active;
    }
}
