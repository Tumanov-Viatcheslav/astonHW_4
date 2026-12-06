package org.astonhw.mappers;


import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.entities.User;
import org.junit.jupiter.api.*;
import org.mapstruct.factory.Mappers;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class UserMapperTest {
    private final UserDtoMapper userDtoMapper = Mappers.getMapper(UserDtoMapper.class);
    private static final Instant CREATED_AT = Instant.parse("2026-11-28T10:00:00Z");

    @BeforeEach
    void printStartTestMessage(TestInfo testInfo) {
        System.out.println("==========" + testInfo.getDisplayName() + " started==========");
    }

    @AfterEach
    void printEndTestMessage(TestInfo testInfo) {
        System.out.println("===========" + testInfo.getDisplayName() + " ended===========");
    }

    @Nested
    @DisplayName("toResponse")
    class ToResponse {

        @Test
        @DisplayName("Map all fields")
        void toResponse_whenMapsAllFields_ok() {
            User user = new User(1L, "ValidName", "valid@email.com", 20, CREATED_AT);

            UserResponse userResponse = userDtoMapper.toResponse(user);

            assertThat(userResponse.id()).isEqualTo(1L);
            assertThat(userResponse.name()).isEqualTo("ValidName");
            assertThat(userResponse.email()).isEqualTo("valid@email.com");
            assertThat(userResponse.age()).isEqualTo(20);
            assertThat(userResponse.createdAt()).isEqualTo(CREATED_AT);
        }

        @Test
        @DisplayName("Null User to null DTO")
        void toResponse_whenNullInput_returnsNull() {
            assertThat(userDtoMapper.toResponse(null)).isNull();
        }
    }

    @Nested
    @DisplayName("toEntity")
    class ToEntity {

        @Test
        @DisplayName("Copy name/email/age")
        void toEntity_whenMapsAllFields_ok() {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", 20);

            User entity = userDtoMapper.toEntity(userRequest);

            assertThat(entity.getName()).isEqualTo("ValidName");
            assertThat(entity.getEmail()).isEqualTo("valid@email.com");
            assertThat(entity.getAge()).isEqualTo(20);
        }

        @Test
        @DisplayName("Null id is ignored")
        void toEntity_whenDoesNotSetId_ok() {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", 20);

            User entity = userDtoMapper.toEntity(userRequest);

            assertThat(entity.getId()).isNull();
        }

        @Test
        @DisplayName("Null createdAt is ignored")
        void toEntity_whenDoesNotSetCreatedAt_ok() {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", 20);

            User entity = userDtoMapper.toEntity(userRequest);

            assertThat(entity.getCreatedAt()).isNull();
        }

        @Test
        @DisplayName("Null DTO to null entity")
        void toEntity_whenNullInput_returnsNull() {
            assertThat(userDtoMapper.toEntity(null)).isNull();
        }

        @Test
        @DisplayName("Null age is copied as null")
        void toEntity_whenNullAge_copiedAsNull() {
            User entity = userDtoMapper.toEntity(new UserRequest("ValidName", "valid@email.com", null));

            assertThat(entity.getAge()).isNull();
        }
    }

    @Nested
    @DisplayName("updateEntityFromDto")
    class UpdateEntityFromDto {

        @Test
        @DisplayName("Update name/email/age")
        void updateEntityFromDto_whenUpdatesAllFields_ok() {
            User existing = new User(1L, "Old", "old@example.com", 20, CREATED_AT);

            userDtoMapper.updateEntityFromDto(new UserRequest("New", "new@example.com", 25), existing);

            assertThat(existing.getName()).isEqualTo("New");
            assertThat(existing.getEmail()).isEqualTo("new@example.com");
            assertThat(existing.getAge()).isEqualTo(25);
        }

        @Test
        @DisplayName("id is ignored")
        void updateEntityFromDto_whenDoesNotOverwriteId_ok() {
            User existing = new User(2L, "Old", "old@example.com", 20, CREATED_AT);

            userDtoMapper.updateEntityFromDto(new UserRequest("New", "new@example.com", 25), existing);

            assertThat(existing.getId()).isEqualTo(2L);
        }

        @Test
        @DisplayName("createdAt is ignored")
        void updateEntityFromDto_whenDoesNotOverwriteCreatedAt_ok() {
            User existing = new User(1L, "Old", "old@example.com", 20, CREATED_AT);

            userDtoMapper.updateEntityFromDto(new UserRequest("New", "new@example.com", 25), existing);

            assertThat(existing.getCreatedAt()).isEqualTo(CREATED_AT);
        }

        @Test
        @DisplayName("Null age is ignored")
        void updateEntityFromDto_whenNullAge_ageDidNotChange() {
            User existing = new User(1L, "Old", "old@example.com", 20, CREATED_AT);

            userDtoMapper.updateEntityFromDto(new UserRequest("New", "new@example.com", null), existing);

            assertThat(existing.getAge()).isEqualTo(20);
        }

        @Test
        @DisplayName("Null name is ignored")
        void updateEntityFromDto_whenNullName_nameDidNotChange() {
            User existing = new User(1L, "Old", "old@example.com", 30, CREATED_AT);

            userDtoMapper.updateEntityFromDto(new UserRequest(null, "new@example.com", 25), existing);

            assertThat(existing.getName()).isEqualTo("Old");
        }

        @Test
        @DisplayName("Null fields are ignored")
        void updateEntityFromDto_whenAllNulls_noChange() {
            User existing = new User(1L, "Old", "old@example.com", 20, CREATED_AT);

            userDtoMapper.updateEntityFromDto(new UserRequest(null, null, null), existing);

            assertThat(existing.getName()).isEqualTo("Old");
            assertThat(existing.getEmail()).isEqualTo("old@example.com");
            assertThat(existing.getAge()).isEqualTo(20);
            assertThat(existing.getId()).isEqualTo(1L);
            assertThat(existing.getCreatedAt()).isEqualTo(CREATED_AT);
        }
    }
}
