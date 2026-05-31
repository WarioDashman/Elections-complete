package com.sem3_5.elections.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a caller lacks the necessary permissions.
 */
/**
 * Exception thrown when an operation requires authentication or elevated privileges (HTTP 401/403).
 */
@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class UnAuthorizedException extends RuntimeException {
    public UnAuthorizedException(String message) {
        super(message);
    }
}
