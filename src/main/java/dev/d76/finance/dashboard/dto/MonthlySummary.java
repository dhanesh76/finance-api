package dev.d76.finance.dashboard.dto;

import java.math.BigDecimal;

public interface MonthlySummary {
    String getMonth();
    BigDecimal getIncome();
    BigDecimal getExpense();
}