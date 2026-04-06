package dev.d76.finance.user.domain.valueobject;

import dev.d76.finance.user.exception.UserErrorCode;
import dev.d76.spring.exception.BusinessException;

import java.util.regex.Pattern;

public record RawPassword(String value) {

    private static final Pattern FORMAT = Pattern.compile(
            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,}$"
    );

    public RawPassword {
        if (value == null || !FORMAT.matcher(value).matches()) {
            throw new BusinessException(UserErrorCode.INVALID_PASSWORD);
        }
    }
}