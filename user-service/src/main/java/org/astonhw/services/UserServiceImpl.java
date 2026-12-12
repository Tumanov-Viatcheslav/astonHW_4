package org.astonhw.services;

import org.astonhw.common.dto.UserEvent;
import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.entities.User;
import org.astonhw.exceptions.UserNotFoundException;
import org.astonhw.kafka.UserEventProducer;
import org.astonhw.mappers.UserDtoMapper;
import org.astonhw.repositories.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;
    private final UserEventProducer userEventProducer;

    public UserServiceImpl(UserRepository userRepository, UserDtoMapper userDtoMapper, UserEventProducer userEventProducer) {
        this.userRepository = userRepository;
        this.userDtoMapper = userDtoMapper;
        this.userEventProducer = userEventProducer;
    }

    /**
     * {@inheritDoc}
     *
     * @param userRequest {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Transactional
    @Override
    public UserResponse create(UserRequest userRequest) {
        User user = userRepository.save(userDtoMapper.toEntity(userRequest));
        userEventProducer.sendUserEvent(UserEvent.created(user.getEmail()));
        return userDtoMapper.toResponse(user);
    }

    /**
     * {@inheritDoc}
     *
     * @param id {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Override
    public Optional<UserResponse> findById(Long id) {
        return userRepository.findById(id).map(userDtoMapper::toResponse);
    }

    /**
     * {@inheritDoc}
     *
     * @param pageable {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Override
    public Page<UserResponse> findAll(Pageable pageable) {
        return userRepository.findAll(pageable).map(userDtoMapper::toResponse);
    }

    /**
     * {@inheritDoc}
     *
     * @param id {@inheritDoc}
     * @param userRequest {@inheritDoc}
     * @return {@inheritDoc}
     */
    @Transactional
    @Override
    public UserResponse update(Long id, UserRequest userRequest) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        userDtoMapper.updateEntityFromDto(userRequest, existingUser);
        User updated = userRepository.save(existingUser);
        return userDtoMapper.toResponse(updated);
    }

    /**
     * {@inheritDoc}
     *
     * @param id {@inheritDoc}
     */
    @Transactional
    @Override
    public void delete(Long id) {
        User existingUser = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        userRepository.deleteById(id);
        userEventProducer.sendUserEvent(UserEvent.deleted(existingUser.getEmail()));
    }
}
