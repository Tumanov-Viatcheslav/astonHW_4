package org.astonhw.repositories;


import org.astonhw.entities.User;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;


@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
@DisplayName("UserRepository tests")
class UserRepositoryTest {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:latest")
                    .withDatabaseName("testdb")
                    .withUsername("testuser")
                    .withPassword("testpassword");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void printStartTestMessage(TestInfo testInfo) {
        System.out.println("==========" + testInfo.getDisplayName() + " started==========");
    }

    @AfterEach
    void printEndTestMessage(TestInfo testInfo) {
        System.out.println("===========" + testInfo.getDisplayName() + " ended===========");
    }

    @Nested
    @DisplayName("Create user")
    class CreateUser {
        @Test
        @DisplayName("Created user")
        void create_whenOk() {
            User user = userRepository.saveAndFlush(new User("ValidName", "valid@email.com", 20));

            assertThat(user.getId()).isNotNull();
            assertThat(user.getCreatedAt()).isNotNull();
            assertThat(user.getName()).isEqualTo("ValidName");
            assertThat(user.getEmail()).isEqualTo("valid@email.com");
            assertThat(user.getAge()).isEqualTo(20);
        }
    }

    @Nested
    @DisplayName("Find user")
    class FindUser {
        @Test
        @DisplayName("Existing user search")
        void findById_whenUserExist_returnUser() {
            User user = userRepository.saveAndFlush(new User("ValidName", "valid@email.com", 20));

            Optional<User> found = userRepository.findById(user.getId());

            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("ValidName");
            assertThat(found.get().getEmail()).isEqualTo("valid@email.com");
            assertThat(found.get().getAge()).isEqualTo(20);
        }

        @Test
        @DisplayName("No such user search")
        void findById_whenUserDoesNotExist_returnEmpty() {
            Optional<User> found = userRepository.findById(4L);

            assertThat(found).isNotPresent();
        }
    }

    @Nested
    @DisplayName("Find all users")
    class FindAllUser {
        @Test
        @DisplayName("Existing users list")
        void findAll_whenUsersExist_returnUser() {
            User user1 = userRepository.saveAndFlush(new User("ValidName1", "valid1@email.com", 20));
            User user2 = userRepository.saveAndFlush(new User("ValidName2", "valid2@email.com", 21));
            User user3 = userRepository.saveAndFlush(new User("ValidName3", "valid3@email.com", 22));

            List<User> users = userRepository.findAll();

            assertThat(users.isEmpty()).isFalse();
            assertThat(users.size()).isEqualTo(3);
            assertThat(user1.getId()).isEqualTo(users.getFirst().getId());
            assertThat(user2.getId()).isEqualTo(users.get(1).getId());
            assertThat(user3.getId()).isEqualTo(users.get(2).getId());
        }

        @Test
        @DisplayName("Empty users list")
        void findAll_whenNoUserExists_returnEmpty() {
            List<User> found = userRepository.findAll();

            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("Update user")
    class UpdateUser {
        @Test
        @DisplayName("User updated")
        void update_whenOk() {
            User user = userRepository.saveAndFlush(new User("ValidName", "valid@email.com", 20));
            Instant createdAt = user.getCreatedAt();

            user.setName("NewValidName");
            user.setEmail("newvalid@email.com");
            user.setAge(30);

            User updatedUser = userRepository.saveAndFlush(user);

            assertThat(updatedUser.getName()).isEqualTo("NewValidName");
            assertThat(updatedUser.getEmail()).isEqualTo("newvalid@email.com");
            assertThat(updatedUser.getAge()).isEqualTo(30);
            assertThat(updatedUser.getCreatedAt()).isEqualTo(createdAt);
        }
    }

    @Nested
    @DisplayName("DELETE /api/users/{id}")
    class DeleteUser {
        @Test
        @DisplayName("Existing user deletion test")
        void deleteById_whenUserExist_returnTrue() {
            User user = userRepository.saveAndFlush(new User("ValidName", "valid@email.com", 20));

            userRepository.deleteById(user.getId());

            List<User> found = userRepository.findAll();

            assertThat(found).isEmpty();
        }
    }

}
