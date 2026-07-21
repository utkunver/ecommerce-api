package com.utku.ecommerceapi.security;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    @Query("""
            select userAccount
            from UserAccount userAccount
            join fetch userAccount.customer customer
            where lower(customer.email) = lower(:email)
            """)
    Optional<UserAccount> findByEmailIgnoreCase(
            @Param("email") String email
    );

    Optional<UserAccount> findByCustomerId(Long customerId);

}
