package org.astonhw.dto;

import jakarta.validation.constraints.*;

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
