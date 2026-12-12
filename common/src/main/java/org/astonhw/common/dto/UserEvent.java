package org.astonhw.common.dto;

/**
 * DTO for user event
 *
 * @param operation operation of event
 * @param email user email
 */
public record UserEvent(
        UserOperation operation,
        String email
        ) {

    /**
     * Creates user event with CREATED user operation
     *
     * @param email user email
     * @return {@link UserEvent} with {@code UserOperation.CREATED}
     */
    public static UserEvent created(String email) {
        return new UserEvent(UserOperation.CREATED, email);
    }

    /**
     * Creates user event with DELETED user operation
     *
     * @param email user email
     * @return {@link UserEvent} with {@code UserOperation.DELETED}
     */
    public static UserEvent deleted(String email) {
        return new UserEvent(UserOperation.DELETED, email);
    }
}
