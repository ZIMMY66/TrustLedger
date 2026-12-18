
package com.trustledger.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public class OpeningBalanceRequest {

    @NotNull(message = "Opening balance amount is required")
    @Positive(message = "Opening balance must be greater than zero")
    private BigDecimal amount;

    public OpeningBalanceRequest() {
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
