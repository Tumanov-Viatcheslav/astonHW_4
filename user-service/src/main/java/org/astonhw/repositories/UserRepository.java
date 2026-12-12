package org.astonhw.repositories;

import org.astonhw.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for managing {@link User} entities
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
}
