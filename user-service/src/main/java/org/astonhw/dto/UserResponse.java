package org.astonhw.dto;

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
public record UserResponse(
        Long id,
        String name,
        String email,
        Integer age,
        Instant createdAt
) {
}
