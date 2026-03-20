package com.rasmusthingholm.cobol_banking_bridge.cobol.services;

import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolBinary;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolOutputParser;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolProcessRunner;
import com.rasmusthingholm.cobol_banking_bridge.interest.dto.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class InterestCalculatorService {

    private final CobolProcessRunner cobolProcessRunner;
    private final CobolOutputParser cobolOutputParser;

    public InterestCalculatorService(CobolProcessRunner cobolProcessRunner, CobolOutputParser cobolOutputParser) {
        this.cobolProcessRunner = cobolProcessRunner;
        this.cobolOutputParser = cobolOutputParser;
    }

    public InterestCalculatorResponse calculateInterest(InterestCalculatorRequest request) throws IOException, InterruptedException {
        var stdin = List.of(
            "%013.2f".formatted(request.principal() != null ? request.principal() : BigDecimal.ZERO),
            "%06.4f".formatted(request.rate() != null ? request.rate() : BigDecimal.ZERO),
            String.valueOf(request.periods()),
            String.valueOf(request.frequency())
        );

        var output = cobolProcessRunner.run(CobolBinary.INTEREST_CALC, stdin);
        var parsedData = cobolOutputParser.parse(output);

        return new InterestCalculatorResponse(
            parsedData.get("STATUS"),
            new BigDecimal(parsedData.getOrDefault("RESULT", "0")),
            new BigDecimal(parsedData.getOrDefault("INTEREST-EARNED", "0"))
        );
    }

}
