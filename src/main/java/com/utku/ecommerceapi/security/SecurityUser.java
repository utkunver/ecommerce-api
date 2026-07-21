package com.utku.ecommerceapi.security;

import com.utku.ecommerceapi.customer.Customer;
import org.springframework.security.core.CredentialsContainer;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public final class SecurityUser implements UserDetails, CredentialsContainer {

    private final Long userAccountId;
    private final Long customerId;
    private final String email;
    private String passwordHash;
    private final UserRole role;
    private final boolean enabled;

    public SecurityUser(Long userAccountId, Long customerId, String email, String passwordHash, UserRole role, boolean enabled) {
        this.userAccountId = Objects.requireNonNull(userAccountId,
                                                    "User account id must not be null"
        );

        this.customerId = Objects.requireNonNull(customerId,
                                                 "Customer id must not be null"
        );

        this.email = normalizeEmail(email);
        this.passwordHash = validatePasswordHash(passwordHash);

        this.role = Objects.requireNonNull(role,
                                           "User role must not be null"
        );

        this.enabled = enabled;
    }

    public static SecurityUser from(UserAccount userAccount) {
        Objects.requireNonNull(userAccount,
                               "User account must not be null"
        );

        Customer customer = userAccount.getCustomer();

        return new SecurityUser(userAccount.getId(),
                                customer.getId(),
                                customer.getEmail(),
                                userAccount.getPasswordHash(),
                                userAccount.getRole(),
                                userAccount.isEnabled() && customer.isActive()
        );
    }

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
        return email;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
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
    public void eraseCredentials() {
        passwordHash = null;
    }

    public Long getUserAccountId() {
        return userAccountId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email must not be blank");
        }

        return email.trim()
                .toLowerCase(Locale.ROOT);
    }

    private static String validatePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash must not be blank");
        }

        return passwordHash;
    }
}