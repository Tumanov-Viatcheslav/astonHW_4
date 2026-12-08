package org.astonhw.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.astonhw.common.dto.UserOperation;

/**
 * DTO for sending email request
 *
 * @param operation not null user operation
 * @param email not null valid user email
 */
public record SendEmailRequest(
        @NotNull(message = "Operation required")
        UserOperation operation,
        @NotBlank(message = "Email required")
        @Email(message = "Email must be valid")
        String email) {
}
