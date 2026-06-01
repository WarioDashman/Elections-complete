package com.sem3_5.elections.exceptions;

/**
 * Standardised error response body returned by the global exception handler.
 */
public record ErrorResponse(int status, String error, String message) {

    public static ErrorResponse of(int status, String error, String message) {
        return new ErrorResponse(status, error, message);
    }
}
