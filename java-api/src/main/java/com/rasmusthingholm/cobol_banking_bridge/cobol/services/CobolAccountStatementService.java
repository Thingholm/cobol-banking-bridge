package com.rasmusthingholm.cobol_banking_bridge.cobol.services;

import com.rasmusthingholm.cobol_banking_bridge.account.dto.AccountStatementRequest;
import com.rasmusthingholm.cobol_banking_bridge.account.dto.AccountStatementResponse;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolBinary;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolOutputParser;
import com.rasmusthingholm.cobol_banking_bridge.cobol.CobolProcessRunner;
import com.rasmusthingholm.cobol_banking_bridge.transaction.Transaction;
import org.springframework.stereotype.Service;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.List;

@Service
public class CobolAccountStatementService {

    private final CobolProcessRunner cobolProcessRunner;
    private final CobolOutputParser cobolOutputParser;

    public CobolAccountStatementService(CobolProcessRunner cobolProcessRunner, CobolOutputParser cobolOutputParser) {
        this.cobolProcessRunner = cobolProcessRunner;
        this.cobolOutputParser = cobolOutputParser;
    }

    public AccountStatementResponse generate(AccountStatementRequest request) throws IOException {
        var tempTransactionsFile= writeTempTransactionsFile(request.transactions());

        try {
            var stdin = List.of(tempTransactionsFile.toString(), "%013.2f".formatted(request.openingBalance()));

            var output = cobolProcessRunner.run(CobolBinary.ACCOUNT_STATEMENT, stdin);
            var parsedData = cobolOutputParser.parse(output);

            return new AccountStatementResponse(
                parsedData.get("STATUS"),
                new BigDecimal(parsedData.getOrDefault("OPENING-BALANCE", "0")),
                new BigDecimal(parsedData.getOrDefault("CLOSING-BALANCE", "0")),
                new BigDecimal(parsedData.getOrDefault("TOTAL-CREDITS", "0")),
                new BigDecimal(parsedData.getOrDefault("TOTAL-DEBITS", "0")),
                Integer.parseInt(parsedData.getOrDefault("TRANS-COUNT", "0"))
            );
        } catch (InterruptedException e) {
            throw new RuntimeException("Failed to generate account statement", e);
        } finally {
            Files.deleteIfExists(tempTransactionsFile);
        }
    }

    private Path writeTempTransactionsFile(List<Transaction> transactions) throws IOException {
        Path tempFile = Files.createTempFile("transactions-", ".txt");
        try (var writer = new BufferedWriter(new FileWriter(tempFile.toFile()))) {
            for (var transaction : transactions) {
                writer.write("%-10s %-10s %013.0f %-20s".formatted(
                        transaction.getOccurredAt().atZone(ZoneId.of("Europe/Copenhagen")).toLocalDate(),
                        transaction.getType(),
                        transaction.getAmount().multiply(new BigDecimal("100")),
                        transaction.getDescription() != null ? transaction.getDescription() : ""
                ));
                writer.newLine();
            }
        }

        return tempFile;
    }
}
