package org.astonhw.controllers;

import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.exceptions.UserNotFoundException;
import org.astonhw.modelassemblers.UserModelAssembler;
import org.astonhw.services.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(UserController.class)
@DisplayName("UserController API tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserModelAssembler userModelAssembler;

    private EntityModel<UserResponse> modelOf(UserResponse userResponse) {
        return EntityModel.of(userResponse,
                Link.of("/api/users/" + userResponse.id(), IanaLinkRelations.SELF),
                Link.of("/api/users", "users"));
    }

    private PagedModel<EntityModel<UserResponse>> pagedModelOf(Page<UserResponse> page) {
        List<EntityModel<UserResponse>> items = page.getContent().stream()
                .map(u -> EntityModel.of(u,
                        Link.of("/api/users/" + u.id(), IanaLinkRelations.SELF)))
                .toList();

        var metadata = new PagedModel.PageMetadata(
                page.getSize(),
                page.getNumber(),
                page.getTotalElements(),
                page.getTotalPages());

        var selfLink = Link.of(
                "/api/users?page=%d&size=%d".formatted(page.getNumber(), page.getSize()),
                IanaLinkRelations.SELF);

        return PagedModel.of(items, metadata, selfLink);
    }

    @Nested
    @DisplayName("POST /api/users")
     class CreateUser {
        @Test
        @DisplayName("Created user, 201")
        void create_whenOk_returns201() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", 20);
            UserResponse userResponse = new UserResponse(1L, "ValidName", "valid@email.com", 20, Instant.now());

            when(userService.create(any(UserRequest.class))).thenReturn(userResponse);
            when(userModelAssembler.toModel(userResponse)).thenReturn(modelOf(userResponse));

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isCreated())
                    .andExpect(header().exists("Location"))
                    .andExpect(header().string("Location", containsString("/users/1")))
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.name").value("ValidName"))
                    .andExpect(jsonPath("$.email").value("valid@email.com"))
                    .andExpect(jsonPath("$.age").value(20))
                    .andExpect(jsonPath("$.createdAt").isNotEmpty())
                    .andExpect(jsonPath("$._links.self.href").value(containsString("/api/users/1")))
                    .andExpect(jsonPath("$._links.users.href").value(containsString("/api/users")));

            verify(userService).create(any(UserRequest.class));
            verify(userModelAssembler).toModel(userResponse);
        }

        @Test
        @DisplayName("Empty name, 400")
        void create_whenEmptyName_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("", "valid@email.com", 20);

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Empty email, 400")
        void create_whenEmptyEmail_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "", 20);

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Invalid email, 400")
        void create_whenEmailIsInvalid_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "invalid-email.com", 20);

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Name is too long, 400")
        void create_whenNameIsTooLong_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("A".repeat(256), "valid@email.com", 20);

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Email is too long, 400")
        void create_whenEmailIsTooLong_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "A".repeat(240) + "@" + "b".repeat(12) + "." + "cc", 20);

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 151})
        @DisplayName("Wrong age, 400")
        void create_whenAgeIsWrong_returns400(Integer age) throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", age);

            mockMvc.perform(
                            post("/api/users")
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }
    }

    @Nested
    @DisplayName("GET /api/users/{id}")
    class GetUser {
        @Test
        @DisplayName("Found user, 200")
        void getById_whenFound_returns200() throws Exception {
            UserResponse userResponse = new UserResponse(1L, "ValidName", "valid@email.com", 20, Instant.now());

            when(userService.findById(1L)).thenReturn(Optional.of(userResponse));
            when(userModelAssembler.toModel(userResponse)).thenReturn(modelOf(userResponse));

            mockMvc.perform(get("/api/users/{id}", 1L))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1))
                    .andExpect(jsonPath("$.name").value("ValidName"))
                    .andExpect(jsonPath("$.email").value("valid@email.com"))
                    .andExpect(jsonPath("$.age").value(20))
                    .andExpect(jsonPath("$._links.self.href").value(containsString("/api/users/1")))
                    .andExpect(jsonPath("$._links.users.href").value(containsString("/api/users")));

            verify(userService).findById(1L);
            verify(userModelAssembler).toModel(userResponse);
        }

        @Test
        @DisplayName("User not found, 404")
        void getById_whenNotFound_returns404() throws Exception {
            when(userService.findById(4L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/users/{id}", 4L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail", containsString("4")));

            verify(userService).findById(4L);
            verifyNoInteractions(userModelAssembler);
        }
    }

    @Nested
    @DisplayName("GET /api/users")
    class GetAllUsers {
        @Test
        @DisplayName("Empty page, 200")
        void getAll_emptyPage_returns200() throws Exception {
            Page<UserResponse> empty = Page.empty();
            when(userService.findAll(any(Pageable.class))).thenReturn(empty);
            when(userModelAssembler.toPagedModel(empty)).thenReturn(pagedModelOf(empty));

            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._links.self").exists())
                    .andExpect(jsonPath("$._embedded.userResponseList").doesNotExist())
                    .andExpect(jsonPath("$.page.totalElements").value(0));

            verify(userService).findAll(any(Pageable.class));
            verify(userModelAssembler).toPagedModel(empty);
        }

        @Test
        @DisplayName("Page ok, 200")
        void getAll_returnsPageContent() throws Exception {
            var list = List.of(
                    new UserResponse(1L, "ValidName1", "valid1@email.com", 21, Instant.now()),
                    new UserResponse(2L, "ValidName2", "valid2@email.com", 22, Instant.now())
            );
            Page<UserResponse> page = new PageImpl<>(list, PageRequest.of(0, 20, Sort.by("id")), 2);
            when(userService.findAll(any(Pageable.class))).thenReturn(page);
            when(userModelAssembler.toPagedModel(page)).thenReturn(pagedModelOf(page));

            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$._links.self.href").value(containsString("/api/users?page=0&size=20")))
                    .andExpect(jsonPath("$._embedded.userResponseList", hasSize(2)))
                    .andExpect(jsonPath("$._embedded.userResponseList[0]._links.self.href")
                            .value(containsString("/api/users/1")))
                    .andExpect(jsonPath("$._embedded.userResponseList[1]._links.self.href")
                            .value(containsString("/api/users/2")))
                    .andExpect(jsonPath("$.page.totalElements").value(2))
                    .andExpect(jsonPath("$.page.number").value(0));

            verify(userService).findAll(any(Pageable.class));
            verify(userModelAssembler).toPagedModel(page);
        }
    }

    @Nested
    @DisplayName("PUT /api/users/{id}")
    class UpdateUser {

        @Test
        @DisplayName("Updated user, 200")
        void update_whenOk_returns200() throws Exception {
            UserResponse existingUser = new UserResponse(1L, "ValidName", "valid@email.com", 20, Instant.now());
            UserRequest userRequest = new UserRequest("NewValidName", "newvalid@email.com", 30);
            UserResponse userResponse = new UserResponse(1L, "NewValidName", "newvalid@email.com", 30, existingUser.createdAt());

            when(userService.update(eq(1L), any(UserRequest.class))).thenReturn(userResponse);
            when(userModelAssembler.toModel(userResponse)).thenReturn(modelOf(userResponse));

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.name").value("NewValidName"))
                    .andExpect(jsonPath("$.email").value("newvalid@email.com"))
                    .andExpect(jsonPath("$.age").value(30))
                    .andExpect(jsonPath("$.createdAt").value(existingUser.createdAt().toString()))
                    .andExpect(jsonPath("$._links.self.href").value(containsString("/api/users/1")))
                    .andExpect(jsonPath("$._links.users.href").value(containsString("/api/users")));

            verify(userService).update(eq(1L), any(UserRequest.class));
            verify(userModelAssembler).toModel(userResponse);
        }

        @Test
        @DisplayName("Empty name, 400")
        void update_whenEmptyName_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("", "valid@email.com", 20);

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Empty email, 400")
        void update_whenEmptyEmail_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "", 20);

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Invalid email, 400")
        void update_whenEmailIsInvalid_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "invalid-email.com", 20);

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Name is too long, 400")
        void update_whenNameIsTooLong_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("A".repeat(256), "valid@email.com", 20);

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("Email is too long, 400")
        void update_whenEmailIsTooLong_returns400() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "A".repeat(240) + "@" + "b".repeat(12) + "." + "cc", 20);

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @ParameterizedTest
        @ValueSource(ints = {-1, 151})
        @DisplayName("Wrong age, 400")
        void update_whenAgeIsWrong_returns400(Integer age) throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", age);

            mockMvc.perform(
                            put("/api/users/{id}", 1L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(userService);
            verifyNoInteractions(userModelAssembler);
        }

        @Test
        @DisplayName("User not found, 404")
        void update_whenUserNotFound_returns404() throws Exception {
            UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", 30);
            when(userService.update(eq(4L), any(UserRequest.class))).thenThrow(new UserNotFoundException(4L));

            mockMvc.perform(
                            put("/api/users/{id}", 4L)
                                    .contentType(MediaType.APPLICATION_JSON)
                                    .content(objectMapper.writeValueAsString(userRequest))
                    )
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail", containsString("4")));

            verify(userService).update(eq(4L), any(UserRequest.class));
            verifyNoInteractions(userModelAssembler);
        }
    }

    @Nested
    @DisplayName("DELETE /api/users/{id}")
    class DeleteUser {
        @Test
        @DisplayName("Deleted user, 204")
        void delete_whenOk_returns200() throws Exception {
            doNothing().when(userService).delete(1L);

            mockMvc.perform(delete("/api/users/{id}", 1L))
                            .andExpect(status().isNoContent());

            verify(userService).delete(1L);
        }

        @Test
        @DisplayName("User not found, 404")
        void delete_whenUserNotFound_returns404() throws Exception {
            doThrow(new UserNotFoundException(4L)).when(userService).delete(4L);

            mockMvc.perform(delete("/api/users/{id}", 4L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail", containsString("4")));

            verify(userService).delete(4L);
        }
    }
}
