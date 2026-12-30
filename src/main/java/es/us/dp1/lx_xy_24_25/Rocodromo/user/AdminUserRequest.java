package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;

import jakarta.validation.constraints.NotNull;

record AdminUserRequest(String username, String email, Integer number,
        @JsonProperty(access = Access.WRITE_ONLY) String password, @NotNull Authorities authority) {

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
