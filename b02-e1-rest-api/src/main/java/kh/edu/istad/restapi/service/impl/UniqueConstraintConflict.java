package kh.edu.istad.restapi.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;

final class UniqueConstraintConflict {
    private static final String UNIQUE_VIOLATION = "23505";

    private UniqueConstraintConflict() {
    }

    static RuntimeException translate(DataIntegrityViolationException exception, String message) {
        if (exception.getMostSpecificCause() instanceof SQLException cause
                && UNIQUE_VIOLATION.equals(cause.getSQLState())) {
            return new ResponseStatusException(HttpStatus.CONFLICT, message, exception);
        }
        return exception;
    }
}
