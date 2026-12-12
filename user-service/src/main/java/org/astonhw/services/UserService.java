package org.astonhw.services;

import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

/**
 * Service interface for CRUD operations on user
 */
public interface UserService {
    /**
     * Creates user
     *
     * @param userRequest user's data
     * @return created user {@link UserResponse}
     */
    UserResponse create(UserRequest userRequest);

    /**
     * Finds user by id
     *
     * @param id requested user's id
     * @return instance of matching {@code Optional<UserResponse>}
     */
    Optional<UserResponse> findById(Long id);

    /**
     * Shows all users
     *
     * @param pageable pagination parameters
     * @return {@link Page} containing matching {@link UserResponse}
     */
    Page<UserResponse> findAll(Pageable pageable);

    /**
     * Updates user
     *
     * @param id requested user's id
     * @param userRequest user's data
     * @return updated user {@link UserResponse}
     */
    UserResponse update(Long id, UserRequest userRequest);

    /**
     * Deletes user
     *
     * @param id requested user's id
     */
    void delete(Long id);
}
