package es.us.dp1.lx_xy_24_25.Rocodromo.matches;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateMatchRequest(
        @NotBlank @Size(min = 3, max = 50)
        @Schema(description = "Match name", example = "Weekend climb") String name,
        @NotBlank
        @Schema(description = "Code used to identify and join the match", example = "climb01") String code,
        @NotNull
        @Schema(description = "Whether the match is public", example = "true") Boolean isPublic) {
}
