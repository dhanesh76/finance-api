package dev.d76.finance.record.dto.request;


import dev.d76.finance.record.domain.model.Category;
import dev.d76.finance.record.domain.model.RecordType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateRecordRequest(

        @NotNull
        @Positive(message = "Amount must be greater than zero.")
        BigDecimal amount,

        @NotNull
        RecordType type,

        @NotNull
        Category category,

        @NotNull
        @PastOrPresent(message = "Date cannot be in the future.")
        LocalDate date,

        String notes
) {}
