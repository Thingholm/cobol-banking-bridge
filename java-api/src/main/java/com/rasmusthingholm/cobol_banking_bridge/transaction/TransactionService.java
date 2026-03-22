package com.rasmusthingholm.cobol_banking_bridge.transaction;

import com.rasmusthingholm.cobol_banking_bridge.account.AccountRepository;
import com.rasmusthingholm.cobol_banking_bridge.cobol.services.TransactionEngineService;
import com.rasmusthingholm.cobol_banking_bridge.transaction.dto.CobolTransactionRequest;
import com.rasmusthingholm.cobol_banking_bridge.transaction.dto.TransactionRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final TransactionEngineService transactionEngineService;


    public TransactionService(TransactionRepository transactionRepository, AccountRepository accountRepository, TransactionEngineService transactionEngineService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.transactionEngineService = transactionEngineService;
    }

    @Transactional
    public void processTransaction(TransactionRequest request) throws IOException, InterruptedException {
        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new RuntimeException("From account cannot be the same as receiving account.");
        }

        var fromAccount = accountRepository.findById(request.fromAccountId())
            .orElseThrow(() -> new RuntimeException("Could not find account with ID: " + request.fromAccountId()));

        var toAccount = accountRepository.findById(request.toAccountId())
            .orElseThrow(() -> new RuntimeException("Could not find account with ID: " + request.toAccountId()));

        var fromResponse = transactionEngineService.process(new CobolTransactionRequest(
            fromAccount.getId(),
            fromAccount.getBalance(),
            request.transactionAmount(),
            TransactionType.DEBIT
        ));

        if (!fromResponse.status().equals("OK")) {
            throw new RuntimeException("Transaction failed");
        }

        var toResponse = transactionEngineService.process(new CobolTransactionRequest(
            toAccount.getId(),
            toAccount.getBalance(),
            request.transactionAmount(),
            TransactionType.CREDIT
        ));

        if (!toResponse.status().equals("OK")) {
            throw new RuntimeException("Transaction failed");
        }

        transactionRepository.save(new Transaction(
            fromAccount.getId(),
            toAccount.getId(),
            TransactionType.DEBIT.name(),
            request.transactionAmount(),
            request.description(),
            fromResponse.status()
        ));

        transactionRepository.save(new Transaction(
            toAccount.getId(),
            fromAccount.getId(),
            TransactionType.CREDIT.name(),
            request.transactionAmount(),
            request.description(),
            toResponse.status()
        ));

        fromAccount.applyBalance(fromResponse.newBalance());
        toAccount.applyBalance(toResponse.newBalance());

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);
    }
}
