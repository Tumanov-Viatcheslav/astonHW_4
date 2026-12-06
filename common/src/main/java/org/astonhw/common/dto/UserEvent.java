package org.astonhw.common.dto;

public record UserEvent(
        UserOperation operation,
        String email
        ) {
    public static UserEvent created(String email) {
        return new UserEvent(UserOperation.CREATED, email);
    }

    public static UserEvent deleted(String email) {
        return new UserEvent(UserOperation.DELETED, email);
    }
}
