package com.rasmusthingholm.cobol_banking_bridge.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

     @Query("""
        SELECT t from Transaction t
        WHERE t.accountId = :accountId
            AND t.occurredAt >= :occurredAtFrom
            AND t.occurredAt < :occurredAtTo
        ORDER BY t.occurredAt DESC
    """)
    List<Transaction> findTransactionsForAccountInPeriod(
            UUID accountId,
            Instant occurredAtFrom,
            Instant occurredAtTo
    );
    
}