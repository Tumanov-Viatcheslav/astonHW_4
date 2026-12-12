package org.astonhw.modelassemblers;

import org.astonhw.controllers.UserController;
import org.astonhw.dto.UserResponse;
import org.jspecify.annotations.NullMarked;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.afford;

@Component
@NullMarked
public class UserModelAssembler implements RepresentationModelAssembler<UserResponse, EntityModel<UserResponse>> {
    private final PagedResourcesAssembler<UserResponse> pagedAssembler;

    public UserModelAssembler(PagedResourcesAssembler<UserResponse> pagedAssembler) {
        this.pagedAssembler = pagedAssembler;
    }

    /**
     * Converts {@link UserResponse} into {@link EntityModel} with links
     *
     * @param userResponse {@link UserResponse} to convert
     * @return wrapper {@link EntityModel} with links
     */
    @Override
    public EntityModel<UserResponse> toModel(UserResponse userResponse) {
        return EntityModel.of(
                userResponse,
                linkTo(methodOn(UserController.class).getById(userResponse.id()))
                        .withSelfRel()
                        .andAffordance(afford(methodOn(UserController.class).update(userResponse.id(), null)))
                        .andAffordance(afford(methodOn(UserController.class).delete(userResponse.id()))),
                linkTo(methodOn(UserController.class).getAll(Pageable.unpaged()))
                        .withRel("users")
                        .andAffordance(afford(methodOn(UserController.class).create(null, null)))
        );
    }

    /**
     * Converts collection of {@link UserResponse} into {@link CollectionModel} of {@link EntityModel} with links
     *
     * @param userResponses collection of {@link UserResponse} to convert
     * @return {@link CollectionModel} of {@link EntityModel} with links
     */
    @Override
    public CollectionModel<EntityModel<UserResponse>> toCollectionModel(Iterable<? extends UserResponse> userResponses) {
        return RepresentationModelAssembler.super.toCollectionModel(userResponses);
    }

    /**
     * Converts {@link Page} of {@link UserResponse} into {@link PagedModel} of {@link EntityModel} with links
     *
     * @param page {@link Page} to convert
     * @return {@link PagedModel} of {@link EntityModel} with links
     */
    public PagedModel<EntityModel<UserResponse>> toPagedModel(Page<UserResponse> page) {
        return pagedAssembler.toModel(page, this);
    }
}
