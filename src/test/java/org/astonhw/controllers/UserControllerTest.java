import org.astonhw.controllers.UserController;
import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.services.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    @DisplayName("POST /api/users — created user, 201")
    void create_whenOk_returns201() throws Exception {
        UserRequest userRequest = new UserRequest("ValidName", "valid@email.com", 20);
        UserResponse userResponse = new UserResponse(1L, "ValidName", "valid@email.com", 20, Instant.now());

        when(userService.create(any(UserRequest.class))).thenReturn(userResponse);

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
                .andExpect(jsonPath("$.createdAt").isNotEmpty());

        verify(userService).create(any(UserRequest.class));
    }

    @Test
    @DisplayName("POST /api/users — empty name, 400")
    void create_whenEmptyName_returns400() throws Exception {
        UserRequest userRequest = new UserRequest("", "valid@email.com", 20);

        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest))
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("POST /api/users — empty email, 400")
    void create_whenEmptyEmail_returns400() throws Exception {
        UserRequest userRequest = new UserRequest("ValidName", "", 20);

        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest))
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("POST /api/users — invalid email, 400")
    void create_whenEmailIsInvalid_returns400() throws Exception {
        UserRequest userRequest = new UserRequest("ValidName", "invalid-email.com", 20);

        mockMvc.perform(
                        post("/api/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(userRequest))
                )
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("GET /api/users/{id} — found user, 200")
    void getById_whenFound_returns200() throws Exception {
        UserResponse userResponse = new UserResponse(1L, "ValidName", "valid@email.com", 20, Instant.now());
        when(userService.findById(1L)).thenReturn(Optional.of(userResponse));

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ValidName"))
                .andExpect(jsonPath("$.email").value("valid@email.com"))
                .andExpect(jsonPath("$.age").value(20));

        verify(userService).findById(1L);
    }

    @Test
    @DisplayName("GET /api/users/{id} — id is not a number, 400")
    void getById_whenInvalidId_returns400() throws Exception {
        mockMvc.perform(get("/api/users/{id}", "abc"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    @DisplayName("GET /api/users/{id} — user not found, 404")
    void getById_whenNotFound_returns404() throws Exception {
        when(userService.findById(4L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/users/{id}", 4L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail", containsString("4")));

        verify(userService).findById(4L);
    }

    @Test
    @DisplayName("GET /api/users — empty page, 200")
    void getAll_emptyPage_returns200() throws Exception {
        Page<UserResponse> empty = Page.empty();
        when(userService.findAll(any(Pageable.class))).thenReturn(empty);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content", hasSize(0)));

        verify(userService).findAll(any(Pageable.class));
    }

    @Test
    @DisplayName("GET /api/users — content в порядке, totalElements корректен")
    void getAll_returnsPageContent() throws Exception {
        var list = List.of(
                new UserResponse(1L, "ValidName1", "valid1@email.com", 21, Instant.now()),
                new UserResponse(2L, "ValidName2", "valid2@email.com", 22, Instant.now())
        );
        Page<UserResponse> page = new PageImpl<>(list, PageRequest.of(0, 20, Sort.by("id")), 2);
        when(userService.findAll(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].name", contains("ValidName1", "ValidName2")));

        verify(userService).findAll(any(Pageable.class));
    }
}
