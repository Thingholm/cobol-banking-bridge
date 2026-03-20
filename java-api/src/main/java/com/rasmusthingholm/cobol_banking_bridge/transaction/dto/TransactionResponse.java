package com.rasmusthingholm.cobol_banking_bridge.transaction.dto;

import java.math.BigDecimal;

public record TransactionResponse (
        String status,
        BigDecimal newBalance
) {}
