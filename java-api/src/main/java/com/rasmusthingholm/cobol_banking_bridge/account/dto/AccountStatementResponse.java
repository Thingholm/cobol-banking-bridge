package com.rasmusthingholm.cobol_banking_bridge.account.dto;

import java.math.BigDecimal;

public record AccountStatementResponse(
    String status,
    BigDecimal openingBalance,
    BigDecimal closingBalance,
    BigDecimal totalCredits,
    BigDecimal totalDebits,
    int transactionCount
) {}
