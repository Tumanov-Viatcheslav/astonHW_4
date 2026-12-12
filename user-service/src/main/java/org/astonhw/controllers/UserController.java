package org.astonhw.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.astonhw.dto.UserRequest;
import org.astonhw.dto.UserResponse;
import org.astonhw.exceptions.UserNotFoundException;
import org.astonhw.modelassemblers.UserModelAssembler;
import org.astonhw.services.UserService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User Controller", description = "API for managing users")
public class UserController {
    private final UserService userService;
    private final UserModelAssembler userModelAssembler;

    public UserController(UserService userService, UserModelAssembler userModelAssembler) {
        this.userService = userService;
        this.userModelAssembler = userModelAssembler;
    }

    @Operation(summary = "Create new user")
    @ApiResponse(responseCode = "201", description = "User created successfully")
    @PostMapping
    public ResponseEntity<EntityModel<UserResponse>> create(
            @Valid @RequestBody UserRequest req,
            UriComponentsBuilder uriBuilder) {
        UserResponse created = userService.create(req);
        return ResponseEntity.created(
                        uriBuilder.path("/api/users/{id}")
                                .buildAndExpand(created.id()).toUri()
                )
                .body(userModelAssembler.toModel(created));
    }

    @Operation(summary = "Get user by id")
    @ApiResponse(responseCode = "200", description = "User found")
    @GetMapping("/{id}")
    public EntityModel<UserResponse> getById(@Parameter(description = "User's id", example = "1") @PathVariable Long id) {
        UserResponse user = userService.findById(id).orElseThrow(() -> new UserNotFoundException(id));
        return userModelAssembler.toModel(user);
    }

    @Operation(summary = "Get list of all users")
    @ApiResponse(responseCode = "200", description = "Returned list of all users")
    @GetMapping
    public PagedModel<EntityModel<UserResponse>> getAll(@Parameter(hidden = true) @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return userModelAssembler.toPagedModel(userService.findAll(pageable));
    }

    @Operation(summary = "Update user")
    @ApiResponse(responseCode = "200", description = "User updated")
    @PutMapping("/{id}")
    public EntityModel<UserResponse> update(@Parameter(description = "User's id", example = "1") @PathVariable Long id,
                               @Valid @RequestBody UserRequest req) {
        return userModelAssembler.toModel(userService.update(id, req));
    }

    @Operation(summary = "Delete user by id")
    @ApiResponse(responseCode = "204", description = "User deleted", content = @Content)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@Parameter(description = "User's id", example = "1") @PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
