package com.rasmusthingholm.cobol_banking_bridge.transaction;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(updatable = false)
    private UUID accountId;

    @Column(updatable = false)
    private UUID relatedAccountId;

    @Column(updatable = false)
    private String type;

    @Column(updatable = false, precision = 13, scale = 2)
    private BigDecimal amount;

    private String description;
    private String status;

    @Column(updatable = false)
    private Instant occurredAt;

    protected Transaction() {}

    public Transaction(UUID accountId, UUID relatedAccountId, String type, BigDecimal amount, String description, String status) {
        this.relatedAccountId = relatedAccountId;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.status = status;
    }

    @PrePersist
    private void prePersist() {
        occurredAt = Instant.now();
    }

    public UUID getId() { return id; }
    public UUID getAccountId() { return accountId; }
    public UUID getRelatedAccountId() { return relatedAccountId; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public Instant getOccurredAt() { return occurredAt; }
}