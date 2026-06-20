package com.wallet.infrastructure.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data JPA repository. Used only by the adapter; the domain depends on
 * the AccountRepository port, not on this interface.
 */
public interface AccountJpaRepository extends JpaRepository<AccountEntity, UUID> {
}
