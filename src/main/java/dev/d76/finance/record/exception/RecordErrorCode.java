package dev.d76.finance.record.exception;

import dev.d76.spring.exception.ErrorCode;
public enum RecordErrorCode implements ErrorCode {

    INVALID_AMOUNT(400, "Amount must be greater than zero"),
    INVALID_DATE(400, "Date cannot be in the future"),
    INVALID_CATEGORY(400, "Invalid category"),
    NOTES_TOO_LONG(400, "Notes cannot exceed 255 characters"),

    RECORD_NOT_FOUND(404, "Financial record not found"),
    RECORD_ALREADY_DELETED(409, "Record already deleted"),

    ACCESS_DENIED_RECORD(403, "You do not have permission to access this record");

    private final int httpStatus;
    private final String message;

    RecordErrorCode(int httpStatus, String message) {
        this.httpStatus = httpStatus;
        this.message = message;
    }

    @Override
    public int getHttpStatus() {
        return httpStatus;
    }

    @Override
    public String defaultMessage() {
        return message;
    }
}