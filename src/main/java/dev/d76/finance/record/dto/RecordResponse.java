package dev.d76.finance.record.dto;

import dev.d76.finance.record.domain.model.FinancialRecord;
import dev.d76.finance.record.domain.model.RecordType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record RecordResponse(
        UUID recordId,
        UUID userId,
        BigDecimal amount,
        RecordType type,
        String category,
        LocalDate date,
        String notes,
        Instant createdAt
) {
    public static RecordResponse from(FinancialRecord record) {
        return new RecordResponse(
                record.getRecordId(),
                record.getUserId(),
                record.getAmount().value(),
                record.getType(),
                record.getCategory().name(),
                record.getDate(),
                record.getNotes(),
                record.getCreatedAt()
        );
    }
}
