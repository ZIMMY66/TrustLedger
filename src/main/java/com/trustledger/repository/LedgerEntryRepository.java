
package com.trustledger.repository;

import com.trustledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.math.BigDecimal;
import java.util.List;

public interface LedgerEntryRepository
        extends JpaRepository<LedgerEntry, Long> {

    // Find every ledger entry belonging to an account.
    List<LedgerEntry> findByAccountId(Long accountId);

    // Find both entries associated with a transaction.
    List<LedgerEntry> findByTransactionId(Long transactionId);

    @Query("""
   

    SELECT COALESCE(
            SUM(
                    CASE
                    WHEN le.entryType = com.trustledger.entity.EntryType.CREDIT
                    THEN le.amount
                    WHEN le.entryType = com.trustledger.entity.EntryType.DEBIT
                    THEN -le.amount
                    ELSE 0
                    END
    ), 0
            )
    FROM LedgerEntry le
    WHERE le.accountId = :accountId
    """)
BigDecimal calculateBalance(@Param("accountId") Long accountId);

}
