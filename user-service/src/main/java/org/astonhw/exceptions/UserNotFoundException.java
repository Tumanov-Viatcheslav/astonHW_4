package org.astonhw.exceptions;

import jakarta.persistence.EntityNotFoundException;

/**
 * Exception thrown when failed to find user
 */
public class UserNotFoundException extends EntityNotFoundException {

    /**
     * @param id requested user's id
     */
    public UserNotFoundException(Long id) {
        super(String.format("User with id=%d not found", id));
    }
}
