package dev.d76.finance.dashboard.dto;

import dev.d76.finance.record.domain.model.Category;
import java.math.BigDecimal;

public record CategorySummary(
        Category category,
        BigDecimal total
) {}