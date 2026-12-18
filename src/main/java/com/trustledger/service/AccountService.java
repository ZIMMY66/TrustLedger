
package com.trustledger.service;

import com.trustledger.entity.Account;
import com.trustledger.entity.LedgerEntry;
import com.trustledger.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.trustledger.repository.LedgerEntryRepository;
import java.math.BigDecimal;
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    // Constructor injection
    public AccountService(
            AccountRepository accountRepository,
            LedgerEntryRepository ledgerEntryRepository) {
        this.accountRepository = accountRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    public Account createAccount(Account account) {

        // Check whether this account number is already registered.
        if (accountRepository.existsByAccountNumber(account.getAccountNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account number already exists"
            );
        }

        // Save the account only if the number is unique.
        return accountRepository.save(account);
    }

    // Retrieve all accounts
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // Retrieve an account by its ID
    public Optional<Account> getAccountById(Long id) {
        return accountRepository.findById(id);
    }

    public Account updateAccount(Long id, Account updatedAccount) {

        // Find the existing account or return 404.
        Account existingAccount = accountRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        // Check whether another account uses the requested account number.
        boolean numberUsedByAnotherAccount =
                accountRepository.existsByAccountNumber(
                        updatedAccount.getAccountNumber()
                )
                        && !existingAccount.getAccountNumber()
                        .equals(updatedAccount.getAccountNumber());

        if (numberUsedByAnotherAccount) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Account number already exists"
            );
        }

        // Update the existing record rather than creating a new one.
        existingAccount.setAccountNumber(updatedAccount.getAccountNumber());
        existingAccount.setAccountHolderName(
                updatedAccount.getAccountHolderName()
        );
        existingAccount.setBankName(updatedAccount.getBankName());

        return accountRepository.save(existingAccount);
    }
    public BigDecimal getAccountBalance(Long accountId) {

        // Check that the account exists.
        accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        // Calculate the balance from ledger entries.
        return ledgerEntryRepository.calculateBalance(accountId);
    }

    public void addOpeningBalance(Long accountId, BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Opening balance must be greater than zero"
            );
        }

        accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        LedgerEntry entry = new LedgerEntry();
        entry.setAccountId(accountId);
        entry.setEntryType(com.trustledger.entity.EntryType.CREDIT);
        entry.setAmount(amount);
        entry.setCreatedAt(java.time.LocalDateTime.now());

        ledgerEntryRepository.save(entry);
    }

    public List<LedgerEntry> getAccountLedgerHistory(Long accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        return ledgerEntryRepository.findByAccountId(accountId);
    }



}

