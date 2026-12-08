package org.astonhw.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

/**
 * DTO for user request into repository
 *
 * @param name not null user's name with size less than 256
 * @param email not null valid user's email with size less than 256
 * @param age user's age in [0,150] interval
 */
public record UserRequest(
        @NotBlank(message = "Name required")
        @Size(max = 255, message = "Name is too long (max 255)")
        String name,

        @NotBlank(message = "Email required")
        @Email(message = "Email must be valid")
        @Size(max = 255, message = "Email is too long (max 255)")
        String email,

        @Min(value = 0, message = "Age must be >= 0")
        @Max(value = 150, message = "Age must be <= 150")
        Integer age
) {
}
