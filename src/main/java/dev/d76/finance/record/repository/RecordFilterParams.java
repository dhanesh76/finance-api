package dev.d76.finance.record.repository;

import dev.d76.finance.record.domain.model.Category;
import dev.d76.finance.record.domain.model.RecordType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecordFilterParams(
        Category category,
        RecordType type,
        LocalDate from,
        LocalDate to,
        BigDecimal minAmount,
        BigDecimal maxAmount
) {}