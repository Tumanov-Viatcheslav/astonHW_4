package org.astonhw.services;

import jakarta.persistence.EntityNotFoundException;
import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.entities.User;
import org.astonhw.exceptions.UserNotFoundException;
import org.astonhw.mappers.UserDtoMapper;
import org.astonhw.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;

    public UserService(UserRepository userRepository, UserDtoMapper userDtoMapper) {
        this.userRepository = userRepository;
        this.userDtoMapper = userDtoMapper;
    }

    @Transactional
    public UserResponse create(UserRequest userRequest) {
        User user = userRepository.save(userDtoMapper.toEntity(userRequest));
        return userDtoMapper.toResponse(user);
    }

    public Optional<UserResponse> findById(Long id) {
        return userRepository.findById(id).map(userDtoMapper::toResponse);
    }

    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(userDtoMapper::toResponse);
    }

    @Transactional
    public UserResponse update(Long id, UserRequest userRequest) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        userDtoMapper.updateEntityFromDto(userRequest, existingUser);
        User updated = userRepository.save(existingUser);
        return userDtoMapper.toResponse(updated);
    }

    @Transactional
    public void delete(Long id) {
        userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        userRepository.deleteById(id);
    }
}
