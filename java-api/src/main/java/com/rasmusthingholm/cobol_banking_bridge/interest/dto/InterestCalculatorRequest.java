package com.rasmusthingholm.cobol_banking_bridge.interest.dto;

import java.math.BigDecimal;

public record InterestCalculatorRequest(
        BigDecimal principal,
        BigDecimal rate,
        int periods,
        int frequency
) {}
