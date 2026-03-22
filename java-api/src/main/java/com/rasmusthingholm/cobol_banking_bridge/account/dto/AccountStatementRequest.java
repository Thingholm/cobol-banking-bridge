package com.rasmusthingholm.cobol_banking_bridge.account.dto;

import com.rasmusthingholm.cobol_banking_bridge.transaction.Transaction;

import java.math.BigDecimal;
import java.util.List;

public record AccountStatementRequest(
    List<Transaction> transactions,
    BigDecimal openingBalance
) {}
