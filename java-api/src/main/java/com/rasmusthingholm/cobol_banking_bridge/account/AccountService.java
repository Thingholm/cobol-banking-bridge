package com.rasmusthingholm.cobol_banking_bridge.account;

import com.rasmusthingholm.cobol_banking_bridge.account.dto.AccountStatementRequest;
import com.rasmusthingholm.cobol_banking_bridge.account.dto.AccountStatementResponse;
import com.rasmusthingholm.cobol_banking_bridge.cobol.services.CobolAccountStatementService;
import com.rasmusthingholm.cobol_banking_bridge.transaction.TransactionRepository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class AccountService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final CobolAccountStatementService cobolAccountStatementService;

    public AccountService(
        TransactionRepository transactionRepository,
        AccountRepository accountRepository,
        CobolAccountStatementService cobolAccountStatementService
    ) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.cobolAccountStatementService = cobolAccountStatementService;
    }

    public AccountStatementResponse generateAccountStatement(UUID accountId, Instant from, Instant to) throws IOException {
        var account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Couldn't find account with ID: " + accountId));

        var transactions = transactionRepository.findTransactionsForAccountInPeriod(accountId, from, to);

        return cobolAccountStatementService.generate(new AccountStatementRequest(transactions, account.getBalance()));
    }

    public BigDecimal getAccountBalance(UUID accountId) {
        var account = accountRepository.findById(accountId)
            .orElseThrow(() -> new RuntimeException("Couldn't find account with ID: " + accountId));

        return account.getBalance();
    }

    public void addAccount(String ownerName) {
        if (ownerName.length() > 100) {
            throw new RuntimeException("Name cannot be longer than 100 characters");
        }

        accountRepository.save(new Account(ownerName));
    }

    public void deleteAccount(UUID accountId) {
        accountRepository.deleteById(accountId);
    }
}
