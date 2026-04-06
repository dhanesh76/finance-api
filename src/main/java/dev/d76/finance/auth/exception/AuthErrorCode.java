package dev.d76.finance.auth.exception;

import dev.d76.spring.exception.ErrorCode;
import org.springframework.http.HttpStatus;

public enum AuthErrorCode implements ErrorCode {

    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "The provided credentials are invalid."),
    ACCESS_DENIED(HttpStatus.FORBIDDEN, "You do not have permission to access this resource."),

    EMAIL_ALREADY_REGISTERED(HttpStatus.CONFLICT, "An account already exists with this email address."),
    REGISTER_SESSION_EXPIRED(HttpStatus.GONE, "Registration session has expired. Please try again."),

    EMAIL_REQUIRED(HttpStatus.BAD_REQUEST, "A valid email address is required."),
    INVALID_AUTH_PROVIDER(HttpStatus.BAD_REQUEST, "The specified authentication provider is not supported."),

    AUTH_PROVIDER_NOT_LINKED(HttpStatus.CONFLICT,
            "This email is not linked to the selected provider. " +
                    "Sign in with a linked method or connect this provider in your account settings."),

    INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "The provided token is invalid or has expired.");

    private final HttpStatus status;
    private final String defaultMessage;

    AuthErrorCode(HttpStatus status, String defaultMessage) {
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