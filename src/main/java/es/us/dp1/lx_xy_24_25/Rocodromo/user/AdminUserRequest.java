package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

record AdminUserRequest(
        @Schema(example = "new-player", description = "Account username") String username,
        @Schema(example = "player@example.test", description = "Account email") String email,
        @Schema(example = "690000001", description = "Optional phone number") Integer number,
        @JsonProperty(access = Access.WRITE_ONLY)
        @Schema(accessMode = Schema.AccessMode.WRITE_ONLY, description = "Required on creation. Leave blank on edits to preserve the password.") String password,
        @NotNull @Schema(description = "Role selected from GET /api/v1/users/authorities") Authorities authority) {

    User toUser() {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setNumber(number);
        user.setPassword(password);
        user.setAuthority(authority);
        return user;
    }
}
