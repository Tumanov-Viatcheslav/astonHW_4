package org.astonhw.modelassemblers;

import org.astonhw.dto.UserResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.PagedModel;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class UserModelAssemblerTest {
    private final PagedResourcesAssembler<UserResponse> pagedAssembler =
            new PagedResourcesAssembler<>(null, UriComponentsBuilder
                    .fromPath("/api/users")
                    .build()
            );

    private final UserModelAssembler userModelAssembler =
            new UserModelAssembler(pagedAssembler);

    private final UserResponse userResponse1 = new UserResponse(
            1L, "ValidName1", "valid1@email.com", 21,
            Instant.now());

    private final UserResponse userResponse2 = new UserResponse(
            2L, "ValidName2", "valid2@email.com", 22,
            Instant.now());

    @Nested
    @DisplayName("toModel")
    class ToModel {

        @Test
        @DisplayName("Self and users links")
        void toModel_whenHasSelfAndUsersLinks() {
            EntityModel<UserResponse> model = userModelAssembler.toModel(userResponse1);

            assertThat(model.getRequiredLink(IanaLinkRelations.SELF).getHref())
                    .isEqualTo("/api/users/1");
            assertThat(model.getRequiredLink("users").getHref())
                    .isEqualTo("/api/users");
        }
    }

    @Nested
    @DisplayName("toPagedModel")
    class ToPagedModel {

        @Test
        @DisplayName("Page metadata")
        void toPagedModel_whenHasPageMetadata() {
            Page<UserResponse> page = new PageImpl<>(
                    List.of(userResponse1, userResponse2),
                    PageRequest.of(0, 2, Sort.by("id")),
                    5
            );

            PagedModel<EntityModel<UserResponse>> model = userModelAssembler.toPagedModel(page);

            assertThat(model.getMetadata()).isNotNull();
            assertThat(model.getMetadata().getSize()).isEqualTo(2);
            assertThat(model.getMetadata().getNumber()).isZero();
            assertThat(model.getMetadata().getTotalElements()).isEqualTo(5);
            assertThat(model.getMetadata().getTotalPages()).isEqualTo(3);
        }

        @Test
        @DisplayName("Each element with self link")
        void toPagedModel_whenEachItemHasSelfLink() {
            Page<UserResponse> page = new PageImpl<>(
                    List.of(userResponse1, userResponse2),
                    PageRequest.of(0, 2),
                    2
            );

            PagedModel<EntityModel<UserResponse>> model = userModelAssembler.toPagedModel(page);

            List<EntityModel<UserResponse>> items = List.copyOf(model.getContent());
            assertThat(items).hasSize(2);
            assertThat(items.get(0).getRequiredLink(IanaLinkRelations.SELF).getHref())
                    .isEqualTo("/api/users/1");
            assertThat(items.get(1).getRequiredLink(IanaLinkRelations.SELF).getHref())
                    .isEqualTo("/api/users/2");
        }

        @Test
        @DisplayName("Empty page, metadata.totalElements=0")
        void toPagedModel_whenEmptyPage() {
            Page<UserResponse> page = Page.empty(PageRequest.of(0, 20));

            PagedModel<EntityModel<UserResponse>> model = userModelAssembler.toPagedModel(page);

            assertThat(model.getContent()).isEmpty();
            assertThat(model.getMetadata().getTotalElements()).isZero();
            assertThat(model.getMetadata().getTotalPages()).isZero();
            assertThat(model.getRequiredLink(IanaLinkRelations.SELF)).isNotNull();
        }
    }
}
