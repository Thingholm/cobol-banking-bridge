package com.rasmusthingholm.cobol_banking_bridge.transaction.dto;

import com.rasmusthingholm.cobol_banking_bridge.transaction.TransactionType;

import java.math.BigDecimal;
import java.util.UUID;

public record CobolTransactionRequest(
    UUID accountId,
    BigDecimal currentBalance,
    BigDecimal transactionAmount,
    TransactionType transactionType
) {}
