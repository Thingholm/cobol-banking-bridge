package com.rasmusthingholm.cobol_banking_bridge.transaction.dto;

import com.rasmusthingholm.cobol_banking_bridge.transaction.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public record TransactionRequest(
    UUID fromAccountId,
    UUID toAccountId,
    BigDecimal transactionAmount,
    String description
) {}
