package com.rasmusthingholm.cobol_banking_bridge.account;

import com.rasmusthingholm.cobol_banking_bridge.account.dto.AccountStatementResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;


    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BigDecimal> getAccountBalance(@PathVariable UUID accountId) {
        var balance = accountService.getAccountBalance(accountId);

        return  ResponseEntity.ok(balance);
    }

    @PostMapping
    public ResponseEntity<Void> createAccount(@RequestBody String ownerName) {
        accountService.addAccount(ownerName);

        return  ResponseEntity.ok().build();
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable UUID accountId) {
        accountService.deleteAccount(accountId);

        return  ResponseEntity.ok().build();
    }

    @GetMapping("/{accountId}/statement")
    public ResponseEntity<AccountStatementResponse> getAccountStatementForRange(
            @PathVariable UUID accountId,
            @RequestParam Instant from,
            @RequestParam Instant to
    ) throws IOException {
        var accountStatement = accountService.generateAccountStatement(accountId, from, to);

        return ResponseEntity.ok(accountStatement);
    }
}
