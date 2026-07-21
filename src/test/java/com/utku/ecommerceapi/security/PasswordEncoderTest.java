package com.utku.ecommerceapi.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncoderTest {

    private final PasswordEncoder passwordEncoder =
            PasswordEncoderFactories.createDelegatingPasswordEncoder();

    @Test
    void shouldEncodeAndMatchPassword() {
        String rawPassword = "StrongPassword123!";

        String encodedPassword =
                passwordEncoder.encode(rawPassword);

        assertThat(encodedPassword)
                .isNotEqualTo(rawPassword);

        assertThat(encodedPassword)
                .startsWith("{bcrypt}");

        assertThat(
                passwordEncoder.matches(
                        rawPassword,
                        encodedPassword
                )
        ).isTrue();

        assertThat(
                passwordEncoder.matches(
                        "WrongPassword",
                        encodedPassword
                )
        ).isFalse();
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {
        String rawPassword = "StrongPassword123!";

        String firstHash =
                passwordEncoder.encode(rawPassword);

        String secondHash =
                passwordEncoder.encode(rawPassword);

        assertThat(firstHash)
                .isNotEqualTo(secondHash);

        assertThat(
                passwordEncoder.matches(
                        rawPassword,
                        firstHash
                )
        ).isTrue();

        assertThat(
                passwordEncoder.matches(
                        rawPassword,
                        secondHash
                )
        ).isTrue();
    }
}