package com.wallet.infrastructure.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * JPA entity for Account. Kept separate from the domain aggregate so persistence
 * concerns (annotations, @Version) do not leak into the pure domain model.
 *
 * @Version enables optimistic locking: on flush JPA runs
 *   UPDATE accounts SET ..., version = version + 1
 *   WHERE id = ? AND version = ?
 * If the row was modified by another transaction the UPDATE matches 0 rows and
 * JPA throws OptimisticLockingFailureException instead of silently overwriting.
 */
@Entity
@Table(name = "accounts")
public class AccountEntity {

    @Id
    private UUID id;

    private String owner;

    private BigDecimal balance;

    @Version
    private Long version;

    protected AccountEntity() {
    }

    public AccountEntity(UUID id, String owner, BigDecimal balance, Long version) {
        this.id = id;
        this.owner = owner;
        this.balance = balance;
        this.version = version;
    }

    public UUID getId() {
        return id;
    }

    public String getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public Long getVersion() {
        return version;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
