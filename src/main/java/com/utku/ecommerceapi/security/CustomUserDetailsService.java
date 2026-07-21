package com.utku.ecommerceapi.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CustomUserDetailsService
        implements UserDetailsService {

    private static final String INVALID_CREDENTIALS_MESSAGE =
            "Invalid email or password";

    private final UserAccountRepository userAccountRepository;

    @Override
    public SecurityUser loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String normalizedEmail = normalizeEmail(username);

        UserAccount userAccount = userAccountRepository
                .findByEmailIgnoreCase(normalizedEmail)
                .orElseThrow(() ->
                                     new UsernameNotFoundException(
                                             INVALID_CREDENTIALS_MESSAGE
                                     )
                );

        return SecurityUser.from(userAccount);
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new UsernameNotFoundException(
                    INVALID_CREDENTIALS_MESSAGE
            );
        }

        return email
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}