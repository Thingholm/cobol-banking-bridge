package com.rasmusthingholm.cobol_banking_bridge.transaction;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
    private String type;

    @Column(updatable = false, precision = 13, scale = 2)
    private BigDecimal amount;

    private String description;
    private String status;

    @Column(updatable = false)
    private LocalDateTime occurredAt;

    protected Transaction() {}

    public Transaction(UUID accountId, String type, BigDecimal amount, String description, String status) {
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.description = description;
        this.status = status;
    }

    @PrePersist
    private void prePersist() {
        occurredAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public UUID getAccountId() { return accountId; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
}