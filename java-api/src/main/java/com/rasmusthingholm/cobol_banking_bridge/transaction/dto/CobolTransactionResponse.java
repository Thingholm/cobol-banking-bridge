package com.rasmusthingholm.cobol_banking_bridge.transaction.dto;

import java.math.BigDecimal;

public record CobolTransactionResponse(
        String status,
        BigDecimal newBalance
) {}
