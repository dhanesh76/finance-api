package dev.d76.finance.user.exception;

import dev.d76.spring.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum UserErrorCode implements ErrorCode {

    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "No account is associated with this email address."),

    INVALID_EMAIL(HttpStatus.BAD_REQUEST, "The provided email address is invalid."),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST,
            "Password must be at least 8 characters and include uppercase, lowercase, digit, and special character."),

    SAME_ROLE(HttpStatus.CONFLICT, "The new role must differ from the current role."),
    ROLE_NOT_FOUND(HttpStatus.NOT_FOUND, "The specified role does not exist."),

    INCORRECT_PASSWORD(HttpStatus.BAD_REQUEST, "The provided password is incorrect."),

    ACCOUNT_NOT_ACTIVE(HttpStatus.CONFLICT, "The account must be active to perform this operation."),
    ACCOUNT_ALREADY_ACTIVE(HttpStatus.CONFLICT, "The account is already active.");

    private final HttpStatus status;
    private final String defaultMessage;

    UserErrorCode(HttpStatus status, String defaultMessage) {
        this.status = status;
        this.defaultMessage = defaultMessage;
    }

    @Override
    public int getHttpStatus() {
        return status.value();
    }

    @Override
    public String defaultMessage() {
        return defaultMessage;
    }
}