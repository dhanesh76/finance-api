package dev.d76.finance.record.domain.valueobject;

import dev.d76.finance.record.exception.RecordErrorCode;
import dev.d76.spring.exception.BusinessException;

import java.math.BigDecimal;
import java.util.Objects;

public record Money(BigDecimal value) {
    public Money {
        Objects.requireNonNull(value);
        if(value.compareTo(BigDecimal.ZERO) < 0){
            throw new BusinessException(RecordErrorCode.INVALID_AMOUNT);
        }
    }
}
