package com.rasmusthingholm.cobol_banking_bridge.cobol.services;

import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolBinary;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolOutputParser;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolProcessRunner;
import com.rasmusthingholm.cobol_banking_bridge.transaction.dto.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionEngineService {

    private final CobolProcessRunner cobolProcessRunner;
    private final CobolOutputParser cobolOutputParser;

    public TransactionEngineService(CobolProcessRunner cobolProcessRunner, CobolOutputParser cobolOutputParser) {
        this.cobolProcessRunner = cobolProcessRunner;
        this.cobolOutputParser = cobolOutputParser;
    }

    public CobolTransactionResponse process(CobolTransactionRequest request) throws IOException, InterruptedException {
        var stdin = List.of(
            String.valueOf(request.accountId()),
            "%013.2f".formatted(request.currentBalance() != null ? request.currentBalance() : BigDecimal.ZERO),
            "%013.2f".formatted(request.transactionAmount() != null ? request.transactionAmount() : BigDecimal.ZERO),
            request.transactionType().name()
        );

        var output = cobolProcessRunner.run(CobolBinary.TRANSACTION_ENGINE, stdin);
        var parsedData = cobolOutputParser.parse(output);

        return new CobolTransactionResponse(
            parsedData.get("STATUS"),
            new BigDecimal(parsedData.getOrDefault("NEW-BALANCE", "0"))
        );
    }

}
