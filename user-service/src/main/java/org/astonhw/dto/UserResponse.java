package org.astonhw.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

/**
 * DTO for user responses from repository
 *
 * @param id
 * @param name
 * @param email
 * @param age
 * @param createdAt
 */
@Schema(description = "Returned user data")
public record UserResponse(
        @Schema(description = "Unique id", example = "1")
        Long id,
        @Schema(description = "User's name", example = "ValidName")
        String name,
        @Schema(description = "User's email", example = "valid@email.com")
        String email,
        @Schema(description = "User's age", example = "20")
        Integer age,
        @Schema(description = "User's age", example = "2026-12-08T14:25:27.625861Z")
        Instant createdAt
) {
}
