package dev.d76.finance.user.domain.valueobject;

import java.util.Objects;
import java.util.UUID;

public record UserId(UUID value) {
    public UserId {
        Objects.requireNonNull(value);
    }
    public UserId() {
        this(UUID.randomUUID());
    }
}
