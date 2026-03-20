package com.rasmusthingholm.cobol_banking_bridge.interest.dto;

import java.math.BigDecimal;

public record InterestCalculatorResponse(
        String status,
        BigDecimal result,
        BigDecimal interestEarned
) {}
