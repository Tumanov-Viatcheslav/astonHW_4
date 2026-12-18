package org.astonhw.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.astonhw.common.dto.UserOperation;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;

/**
 * DTO for sending email request
 *
 * @param operation not null user operation
 * @param email not null valid user email
 */
@Schema(description = "Notification data")
public record SendEmailRequest(
        @Schema(description = "Operation to notify", example = "CREATED", requiredMode = REQUIRED)
        @NotNull(message = "Operation required")
        UserOperation operation,
        @Schema(description = "Email where to send", example = "valid@email.com", format = "email", requiredMode = REQUIRED)
        @NotBlank(message = "Email required")
        @Email(message = "Email must be valid")
        String email) {
}
