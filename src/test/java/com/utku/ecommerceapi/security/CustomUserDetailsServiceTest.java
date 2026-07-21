package com.utku.ecommerceapi.security;

import com.utku.ecommerceapi.customer.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    private CustomUserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {
        userDetailsService = new CustomUserDetailsService(
                userAccountRepository
        );
    }

    @Test
    void loadUserByUsername_shouldNormalizeEmailAndReturnSecurityUser() {
        Customer customer = Customer.builder()
                .id(1L)
                .firstName("Utku")
                .lastName("Ünver")
                .email("utku@example.com")
                .active(true)
                .build();

        UserAccount userAccount = UserAccount.builder()
                .id(10L)
                .customer(customer)
                .passwordHash("{bcrypt}encoded-password")
                .role(UserRole.CUSTOMER)
                .enabled(true)
                .build();

        when(
                userAccountRepository.findByEmailIgnoreCase(
                        "utku@example.com"
                )
        ).thenReturn(Optional.of(userAccount));

        SecurityUser result =
                userDetailsService.loadUserByUsername(
                        " UTKU@example.com "
                );

        assertThat(result.getUserAccountId()).isEqualTo(10L);
        assertThat(result.getCustomerId()).isEqualTo(1L);
        assertThat(result.getUsername())
                .isEqualTo("utku@example.com");
        assertThat(result.getPassword())
                .isEqualTo("{bcrypt}encoded-password");
        assertThat(result.getRole())
                .isEqualTo(UserRole.CUSTOMER);
        assertThat(result.isEnabled()).isTrue();

        assertThat(result.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_CUSTOMER");

        verify(userAccountRepository)
                .findByEmailIgnoreCase("utku@example.com");
    }

    @Test
    void loadUserByUsername_shouldThrowWhenAccountDoesNotExist() {
        when(
                userAccountRepository.findByEmailIgnoreCase(
                        "missing@example.com"
                )
        ).thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                                   userDetailsService.loadUserByUsername(
                                           " MISSING@example.com "
                                   )
        )
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Invalid email or password");

        verify(userAccountRepository)
                .findByEmailIgnoreCase("missing@example.com");
    }

    @Test
    void loadUserByUsername_shouldThrowWhenEmailIsBlank() {
        assertThatThrownBy(() ->
                                   userDetailsService.loadUserByUsername("   ")
        )
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void loadUserByUsername_shouldDisablePrincipalWhenCustomerIsInactive() {
        Customer customer = Customer.builder()
                .id(1L)
                .firstName("Utku")
                .lastName("Ünver")
                .email("utku@example.com")
                .active(false)
                .build();

        UserAccount userAccount = UserAccount.builder()
                .id(10L)
                .customer(customer)
                .passwordHash("{bcrypt}encoded-password")
                .role(UserRole.CUSTOMER)
                .enabled(true)
                .build();

        when(
                userAccountRepository.findByEmailIgnoreCase(
                        "utku@example.com"
                )
        ).thenReturn(Optional.of(userAccount));

        SecurityUser result =
                userDetailsService.loadUserByUsername(
                        "utku@example.com"
                );

        assertThat(result.isEnabled()).isFalse();
    }

    @Test
    void loadUserByUsername_shouldDisablePrincipalWhenAccountIsDisabled() {
        Customer customer = Customer.builder()
                .id(1L)
                .firstName("Utku")
                .lastName("Ünver")
                .email("utku@example.com")
                .active(true)
                .build();

        UserAccount userAccount = UserAccount.builder()
                .id(10L)
                .customer(customer)
                .passwordHash("{bcrypt}encoded-password")
                .role(UserRole.CUSTOMER)
                .enabled(false)
                .build();

        when(
                userAccountRepository.findByEmailIgnoreCase(
                        "utku@example.com"
                )
        ).thenReturn(Optional.of(userAccount));

        SecurityUser result =
                userDetailsService.loadUserByUsername(
                        "utku@example.com"
                );

        assertThat(result.isEnabled()).isFalse();
    }
}