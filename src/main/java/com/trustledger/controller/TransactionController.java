
package com.trustledger.controller;

import com.trustledger.dto.TransferRequest;
import com.trustledger.entity.Transaction;
import com.trustledger.service.TransactionService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transferMoney(
            @Valid   @RequestBody TransferRequest request) {

        Transaction transaction =
                transactionService.transferMoney(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Transaction>> getAccountTransactionHistory(
            @PathVariable Long accountId) {

        return ResponseEntity.ok(
                transactionService.getAccountTransactionHistory(accountId)
        );
    }
}
