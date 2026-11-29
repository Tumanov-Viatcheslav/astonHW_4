package org.astonhw.dto;

import org.astonhw.entities.User;

public final class UserDtoMapper {
    private UserDtoMapper() {
    }

    public static User toEntity(UserRequest userRequest) {
        return new User(userRequest.name(), userRequest.email(), userRequest.age());
    }
}
