package dev.d76.finance.dashboard.dto;

import dev.d76.finance.record.domain.model.Category;
import dev.d76.finance.record.domain.model.RecordType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record RecentRecord(
        UUID recordId,
        BigDecimal amount,
        RecordType type,
        Category category,
        LocalDate date,
        String notes
) {}