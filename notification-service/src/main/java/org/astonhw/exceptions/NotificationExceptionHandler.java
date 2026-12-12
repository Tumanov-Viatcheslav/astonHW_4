package org.astonhw.exceptions;

import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.stream.Collectors;

/**
 * Exception handler for notification rest controller
 * Intercepts exceptions and maps them to {@link ProblemDetail} responses
 */
@RestControllerAdvice
public class NotificationExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(NotificationExceptionHandler.class);

    /**
     * Handles {@link EmailSendingException}
     *
     * @param exception thrown {@link EmailSendingException}
     * @return {@link ProblemDetail} instance with HTTP status 500
     */
    @ExceptionHandler(EmailSendingException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ApiResponse(
            responseCode = "500",
            description = "Failed to send email",
            content = @Content(
                    mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)
            )
    )
    public ProblemDetail handleEmailSendingFailed(EmailSendingException exception) {
        logger.warn("Error - failed sending email: {}", exception.getMessage());
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
        problemDetail.setTitle("Failed sending email");
        problemDetail.setType(URI.create("https://astonhw.org/errors/failed-email"));
        return problemDetail;
    }

    /**
     * Handles {@link MethodArgumentNotValidException} validation errors
     *
     * @param exception thrown {@link MethodArgumentNotValidException}
     * @return {@link ProblemDetail} instance with HTTP status 400
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ApiResponse(
            responseCode = "400",
            description = "Email validation failed",
            content = @Content(
                    mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)
            )
    )
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        String details = exception.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, details);
        pd.setTitle("Validation failed");
        return pd;
    }
}
