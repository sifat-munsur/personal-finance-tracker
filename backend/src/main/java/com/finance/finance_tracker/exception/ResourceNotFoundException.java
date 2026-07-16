package com.finance.finance_tracker.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
// Tells Spring to return 404 when this exception is thrown
// Works together with GlobalExceptionHandler for clean JSON responses

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(resourceName + " not found with id: " + id);
        // Example message: "ExpenseService not found with id: 42"
        // This message appears in the JSON error response
    }

}
