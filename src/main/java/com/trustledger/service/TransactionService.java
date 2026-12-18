
package com.trustledger.service;

import com.trustledger.dto.TransferRequest;
import com.trustledger.entity.Account;
import com.trustledger.entity.Transaction;
import com.trustledger.entity.LedgerEntry;
import com.trustledger.entity.TransactionStatus;
import com.trustledger.entity.EntryType;
import com.trustledger.repository.AccountRepository;
import com.trustledger.repository.TransactionRepository;
import com.trustledger.repository.LedgerEntryRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final LedgerEntryRepository ledgerEntryRepository;

    public TransactionService(
            AccountRepository accountRepository,
            TransactionRepository transactionRepository,
            LedgerEntryRepository ledgerEntryRepository) {

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public Transaction transferMoney(TransferRequest request) {

        Long senderId = request.getSenderAccountId();
        Long receiverId = request.getReceiverAccountId();
        BigDecimal amount = request.getAmount();

        if (senderId == null || receiverId == null || amount == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "All transfer fields are required"
            );
        }

        if (senderId.equals(receiverId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sender and receiver cannot be the same"
            );
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer amount must be greater than zero"
            );
        }

        Account sender = accountRepository.findById(senderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Sender account not found"
                ));

        Account receiver = accountRepository.findById(receiverId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Receiver account not found"
                ));

        BigDecimal balance =
                ledgerEntryRepository.calculateBalance(senderId);

        if (balance.compareTo(amount) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient account balance"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        Transaction transaction = new Transaction();
        transaction.setSenderAccountId(sender.getId());
        transaction.setReceiverAccountId(receiver.getId());
        transaction.setAmount(amount);
        transaction.setStatus(TransactionStatus.COMPLETED);
        transaction.setCreatedAt(now);

        Transaction savedTransaction =
                transactionRepository.save(transaction);

        LedgerEntry debit = new LedgerEntry();
        debit.setTransactionId(savedTransaction.getId());
        debit.setAccountId(senderId);
        debit.setEntryType(EntryType.DEBIT);
        debit.setAmount(amount);
        debit.setCreatedAt(now);

        LedgerEntry credit = new LedgerEntry();
        credit.setTransactionId(savedTransaction.getId());
        credit.setAccountId(receiverId);
        credit.setEntryType(EntryType.CREDIT);
        credit.setAmount(amount);
        credit.setCreatedAt(now);

        ledgerEntryRepository.save(debit);
        ledgerEntryRepository.save(credit);

        return savedTransaction;
    }

    public List<Transaction> getAccountTransactionHistory(Long accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Account not found"
                ));

        return transactionRepository
                .findBySenderAccountIdOrReceiverAccountIdOrderByCreatedAtDesc(
                        accountId, accountId
                );
    }

}
