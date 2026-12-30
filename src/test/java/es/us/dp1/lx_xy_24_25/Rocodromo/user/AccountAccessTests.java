package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(properties = {
        "ROCODROMO_ADMIN_PASSWORD=admin-test-password",
        "spring.datasource.url=jdbc:h2:mem:account-access-tests"
})
@AutoConfigureMockMvc
@Transactional
class AccountAccessTests {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;
    @Autowired private UserService users;
    @Autowired private AuthoritiesService authorities;

    @Test
    void publicRegistrationCreatesPlayersAndProfileAccessRequiresOwnership() throws Exception {
        mvc.perform(post("/api/v1/auth/signup").contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"test-player","password":"player-password",
                         "email":"player@example.test","authority":"ADMIN"}
                        """)).andExpect(status().isOk());

        JsonNode session = signIn("test-player", "player-password");
        String bearer = "Bearer " + session.get("token").asText();
        int id = session.get("id").asInt();
        int otherProfile = users.findUser("player1").getId();
        String ownProfile = "/api/v1/profile/" + id;

        mvc.perform(get(ownProfile)).andExpect(status().isUnauthorized());
        mvc.perform(get(ownProfile).header("Authorization", bearer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotHaveJsonPath());
        mvc.perform(get("/api/v1/profile/{id}", otherProfile).header("Authorization", bearer))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/profile/{id}", otherProfile).header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content("{}")).andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/profile/{id}", otherProfile).header("Authorization", bearer))
                .andExpect(status().isForbidden());
        mvc.perform(put(ownProfile).header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("email", "updated@example.test",
                        "authority", authorities.findByAuthority("ADMIN")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("updated@example.test"))
                .andExpect(jsonPath("$.authority.authority").value("PLAYER"));
        mvc.perform(get("/api/v1/users").header("Authorization", bearer))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanCreateAndResetPasswordsWithoutExposingThem() throws Exception {
        String bearer = "Bearer " + signIn("admin1", "admin-test-password").get("token").asText();
        Authorities player = authorities.findByAuthority("PLAYER");

        String created = mvc.perform(post("/api/v1/users").header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON).content(mapper.writeValueAsString(Map.of(
                        "username", "managed-player", "email", "managed@example.test",
                        "authority", player, "password", "initial-password"))))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.password").doesNotHaveJsonPath())
                .andReturn().getResponse().getContentAsString();
        int id = mapper.readTree(created).get("id").asInt();
        signIn("managed-player", "initial-password");

        updateManagedUser(id, bearer, player, "");
        signIn("managed-player", "initial-password");
        updateManagedUser(id, bearer, player, "updated-password");
        signIn("managed-player", "updated-password");
        mvc.perform(post("/api/v1/auth/signin").contentType(MediaType.APPLICATION_JSON)
                .content(credentials("managed-player", "initial-password"))).andExpect(status().isBadRequest());
    }

    @Test
    void lastAdministratorCannotBeDemoted() throws Exception {
        JsonNode session = signIn("admin1", "admin-test-password");
        String bearer = "Bearer " + session.get("token").asText();
        int adminId = session.get("id").asInt();

        mvc.perform(put("/api/v1/users/{id}", adminId).header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("authority", authorities.findByAuthority("PLAYER")))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("At least one administrator must remain in the game."));

        mvc.perform(delete("/api/v1/users/{id}", adminId).header("Authorization", bearer))
                .andExpect(status().isForbidden());
    }

    @Test
    void anotherAdministratorAllowsDemotion() throws Exception {
        JsonNode session = signIn("admin1", "admin-test-password");
        String bearer = "Bearer " + session.get("token").asText();
        int adminId = session.get("id").asInt();

        mvc.perform(post("/api/v1/users").header("Authorization", bearer).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("username", "second-admin",
                        "password", "second-admin-password", "email", "second-admin@example.test",
                        "authority", authorities.findByAuthority("ADMIN")))))
                .andExpect(status().isCreated());

        updateManagedUser(adminId, bearer, authorities.findByAuthority("PLAYER"), "");
        JsonNode second = signIn("second-admin", "second-admin-password");
        mvc.perform(delete("/api/v1/users/{id}", adminId)
                .header("Authorization", "Bearer " + second.get("token").asText()))
                .andExpect(status().isOk());
    }

    private void updateManagedUser(int id, String bearer, Authorities authority, String password) throws Exception {
        mvc.perform(put("/api/v1/users/{id}", id).header("Authorization", bearer)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Map.of("authority", authority, "password", password))))
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotHaveJsonPath());
    }

    private JsonNode signIn(String username, String password) throws Exception {
        return mapper.readTree(mvc.perform(post("/api/v1/auth/signin").contentType(MediaType.APPLICATION_JSON)
                .content(credentials(username, password))).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString());
    }

    private String credentials(String username, String password) throws Exception {
        return mapper.writeValueAsString(Map.of("username", username, "password", password));
    }
}
