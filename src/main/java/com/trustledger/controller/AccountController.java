
package com.trustledger.controller;

import com.trustledger.entity.Account;
import com.trustledger.entity.LedgerEntry;
import com.trustledger.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;
import java.util.List;
import java.math.BigDecimal;
import com.trustledger.dto.OpeningBalanceRequest;
import org.springframework.web.bind.annotation.PatchMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Create a new account
    @PostMapping
    public Account createAccount(@Valid @RequestBody Account account) {
        return accountService.createAccount(account);
    }

    // Retrieve all accounts
    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    // Retrieve an account by ID
    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(
            @PathVariable Long id) {

        return accountService.getAccountById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.status(HttpStatus.NOT_FOUND).build());

    }

    @GetMapping("/{id}/balance")
    public BigDecimal getAccountBalance(@PathVariable Long id) {
        return accountService.getAccountBalance(id);
    }


    @PutMapping("/{id}")
    public Account updateAccount(
            @PathVariable Long id,
            @Valid @RequestBody Account account) {

        return accountService.updateAccount(id, account);
    }
    @PostMapping("/{id}/opening-balance")
    public ResponseEntity<String> addOpeningBalance(
            @PathVariable Long id,
            @Valid @RequestBody OpeningBalanceRequest request) {

        accountService.addOpeningBalance(id, request.getAmount());

        return ResponseEntity.ok("Opening balance added successfully");
    }


    @GetMapping("/{id}/ledger")
    public ResponseEntity<List<LedgerEntry>> getAccountLedgerHistory(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                accountService.getAccountLedgerHistory(id)
        );
    }

}
