package dev.d76.finance.user.domain.valueobject;

public record EncodedPassword(String value) {
    public EncodedPassword {
        if (value == null || value.isBlank()) {
            // Internal invariant — this is a programming error, not user input
            throw new IllegalStateException("Encoded password must not be null or blank.");
        }
    }
}