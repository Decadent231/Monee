package com.money.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class BudgetRequest {
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;

    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "月份格式必须为YYYY-MM")
    private String month;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }
}
