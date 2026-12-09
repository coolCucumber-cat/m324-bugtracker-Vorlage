package ch.clip.trackzilla.common;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TicketDto(
        Integer id,
        @NotBlank String title,
        @NotBlank String description,
        @NotNull Integer applicationId,
        @NotNull Integer personId) {
}
