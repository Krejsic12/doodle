package inizio.interview.doodle.presentation;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

// Global exception handler for REST API, providing custom responses for specific exceptions and logging unhandled exceptions.
@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {
    // Logger for logging unhandled exceptions and other relevant information.
    private static final Logger LOGGER = LoggerFactory.getLogger(RestExceptionHandler.class);

    @ExceptionHandler(value = { IllegalArgumentException.class })
    protected ResponseEntity<Object> handleIllegalArgument(
            RuntimeException ex,
            WebRequest request
    ) {
        String body = "Supplied argument was illegal";
        return handleExceptionInternal(ex, body, new HttpHeaders(),
                HttpStatus.BAD_REQUEST, request);
    }

    @ExceptionHandler(value = { EntityNotFoundException.class })
    protected ResponseEntity<Object> handleNonExistingEntity(
            RuntimeException ex,
            WebRequest request
    ) {
        String body = "Supplied entity does not exist";
        return handleExceptionInternal(ex, body, new HttpHeaders(),
                HttpStatus.UNPROCESSABLE_CONTENT, request);
    }

    @ExceptionHandler(value = { Exception.class })
    protected ResponseEntity<Object> handleGenericException(
            RuntimeException ex,
            WebRequest request
    ) {
        // Traverse the exception chain to find the root cause of the exception.
        Throwable rootCause = ex;
        while (rootCause.getCause() != null) {
            rootCause = rootCause.getCause();
        }

        // Log the root cause of the exception, redacting sensitive information such as API keys from the log message.
        String message = rootCause.getMessage();
        String apiKey = System.getenv("SERPAPI_API_KEY");
        if (message != null && apiKey != null && !apiKey.isBlank()) {
            message = message.replace(apiKey, "[REDACTED]");
        }
        LOGGER.error("Unhandled API exception [{}]: {}", rootCause.getClass().getSimpleName(), message);

        String body = "An unexpected error occurred";
        return handleExceptionInternal(ex, body, new HttpHeaders(),
                HttpStatus.INTERNAL_SERVER_ERROR, request);
    }
}
