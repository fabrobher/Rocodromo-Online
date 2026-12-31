package es.us.dp1.lx_xy_24_25.Rocodromo.matches;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

public record EditMatchRequest(
        @Size(min = 3, max = 50)
        @Schema(description = "New match name, if supplied", example = "Weekend climb") String name,
        @Pattern(regexp = "(?s).*\\S.*", message = "Code must not be blank")
        @Schema(description = "New match code, if supplied", example = "climb01") String code,
        @Schema(description = "New visibility, if supplied", example = "true") Boolean isPublic) {
}
