package dev.d76.finance.record.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record RecordId(UUID value) {
    public RecordId{
        Objects.requireNonNull(value);
    }
    public RecordId(){
        this(UUID.randomUUID());
    }
}
