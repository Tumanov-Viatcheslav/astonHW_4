package org.astonhw.services;

import org.astonhw.common.dto.UserEvent;
import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.entities.User;
import org.astonhw.exceptions.UserNotFoundException;
import org.astonhw.kafka.UserEventProducer;
import org.astonhw.mappers.UserDtoMapper;
import org.astonhw.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private UserEventProducer userEventProducer;

    UserDtoMapper mapper = Mappers.getMapper(UserDtoMapper.class);
    private UserService userService;

    private static final Instant CREATED_AT = Instant.parse("2026-11-28T10:00:00Z");

    @BeforeEach
    void setUpAndPrintStartTestMessage(TestInfo testInfo) {
        userService = new UserServiceImpl(userRepository, mapper, userEventProducer);
    }

    @Nested
    @DisplayName("Create user method - 'create'")
    class CreateUser {
        private UserRequest userRequest;

        @BeforeEach
        void setUp() {
            userRequest = new UserRequest("ValidName", "valid@email.com", 20);
        }

        @Test
        @DisplayName("Valid user creation")
        void create_whenOk() {
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse userResponse = userService.create(userRequest);
            verify(userRepository).save(any(User.class));
            verify(userEventProducer).sendUserEvent(UserEvent.created(userRequest.email()));

            assertThat(userResponse.name()).isEqualTo("ValidName");
            assertThat(userResponse.email()).isEqualTo("valid@email.com");
            assertThat(userResponse.age()).isEqualTo(20);
        }
    }

    @Nested
    @DisplayName("Find user method - 'findById'")
    class FindUser {
        private User validUser;

        @BeforeEach
        void setUp() {
            validUser = new User(1L, "ValidName", "valid@email.com", 20);
        }

        @Test
        @DisplayName("Valid user search")
        void findById_whenOk() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(validUser));

            UserResponse userResponse = userService.findById(1L).orElse(null);

            verify(userRepository).findById(1L);

            assertThat(userResponse).isNotNull();
            assertThat(userResponse.name()).isEqualTo("ValidName");
            assertThat(userResponse.email()).isEqualTo("valid@email.com");
            assertThat(userResponse.age()).isEqualTo(20);
        }
    }

    @Nested
    @DisplayName("Find all users method - 'findAll'")
    class FindAllUsers {
        private List<User> validUsersList;
        Pageable pageable;

        @BeforeEach
        void setUp() {
            validUsersList = List.of(
                    new User(1L, "ValidName1", "valid1@email.com", 20),
                    new User(2L, "ValidName2", "valid2@email.com", 30)
            );
            pageable = PageRequest.of(0, 20, Sort.by("id"));
        }

        @Test
        @DisplayName("Valid user search")
        void findAll_whenOk() {
            when(userRepository.findAll(pageable)).thenReturn(new PageImpl<>(validUsersList));

            Page<UserResponse> users = userService.findAll(pageable);
            verify(userRepository).findAll(any(Pageable.class));

            assertThat(users.getTotalElements()).isEqualTo(2);
        }
    }

    @Nested
    @DisplayName("Update user method - 'update'")
    class UpdateUser {
        private UserResponse existingUser;
        private UserRequest updatedUser;

        @BeforeEach
        void setUp() {
            existingUser = new UserResponse(1L, "ValidName", "valid@email.com", 20, CREATED_AT);
            updatedUser = new UserRequest("NewValidName", "newvalid@email.com", 22);
        }

        @Test
        @DisplayName("Valid user update")
        void update_whenOk() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(new User(1L, "ValidName", "valid@email.com", 20, CREATED_AT)));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

            UserResponse result = userService.update(existingUser.id(), updatedUser);
            verify(userRepository).save(any(User.class));

            assertThat(result.name()).isEqualTo("NewValidName");
            assertThat(result.email()).isEqualTo("newvalid@email.com");
            assertThat(result.age()).isEqualTo(22);
        }

        @Test
        @DisplayName("User not found update")
        void update_whenUserDoesNotExist_throwsException() {
            when(userRepository.findById(2L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.update(2L, updatedUser))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("2");
        }
    }

    @Nested
    @DisplayName("Delete user method - 'deleteById'")
    class DeleteUser {
        @Test
        @DisplayName("Existing user deletion")
        void deleteById_whenUserExist_returnTrue() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(new User(1L, "ValidName", "valid@email.com", 20, CREATED_AT)));

            userService.delete(1L);

            verify(userRepository).findById(1L);
            verify(userRepository).deleteById(1L);
            verify(userEventProducer).sendUserEvent(UserEvent.deleted("valid@email.com"));
        }

        @Test
        @DisplayName("No such user deletion test")
        void deleteById_whenUserDoesNotExist_returnFalse() {
            when(userRepository.findById(2L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> userService.delete(2L))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessageContaining("2");

            verifyNoInteractions(userEventProducer);
        }
    }
}
