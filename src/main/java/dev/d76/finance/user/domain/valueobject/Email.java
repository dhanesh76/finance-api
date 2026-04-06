package dev.d76.finance.user.domain.valueobject;

import dev.d76.finance.user.exception.UserErrorCode;
import dev.d76.spring.exception.BusinessException;

import java.util.regex.Pattern;

public record Email(String value) {

    private static final Pattern FORMAT = Pattern.compile(
            "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"
    );

    public Email {
        if (value == null || value.isBlank()) {
            throw new BusinessException(UserErrorCode.INVALID_EMAIL, "Email must not be null or blank.");
        }
        String normalized = value.strip().toLowerCase();
        if (!FORMAT.matcher(normalized).matches()) {
            throw new BusinessException(UserErrorCode.INVALID_EMAIL, "\"" + value + "\" is not a valid email address.");
        }
        value = normalized;
    }
}