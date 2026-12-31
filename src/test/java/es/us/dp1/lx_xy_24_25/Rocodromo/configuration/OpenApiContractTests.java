package es.us.dp1.lx_xy_24_25.Rocodromo.configuration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:openapi-contract-tests")
@AutoConfigureMockMvc
@Transactional
class OpenApiContractTests {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void documentsTheRealApiAndCanBeExported() throws Exception {
        JsonNode docs = read(mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        int operations = 0;
        var paths = docs.get("paths").fields();
        while (paths.hasNext()) {
            var path = paths.next();
            var methods = path.getValue().fields();
            while (methods.hasNext()) {
                var method = methods.next();
                if (!Set.of("get", "post", "put", "delete", "patch").contains(method.getKey())) {
                    continue;
                }
                JsonNode operation = method.getValue();
                assertFalse(operation.path("summary").asText().isBlank(), path.getKey());
                assertFalse(operation.path("description").asText().isBlank(), path.getKey());
                operations++;
            }
        }
        assertTrue(operations > 0);
        assertEquals("MIT", docs.at("/info/license/name").asText());
        assertEquals("/", docs.at("/servers/0/url").asText());
        assertEquals("bearer", docs.at("/components/securitySchemes/bearerAuth/scheme").asText());
        Set<String> tags = new HashSet<>();
        docs.path("tags").forEach(tag -> tags.add(tag.path("name").asText()));
        assertTrue(tags.containsAll(Set.of("Authentication", "Profiles", "Users", "Matches", "Lobby", "Gameplay", "Session")));
        assertEquals(tags.size(), docs.path("tags").size());

        JsonNode pathsNode = docs.path("paths");
        JsonNode login = pathsNode.path("/api/v1/auth/signin").path("post");
        assertEquals("#/components/schemas/JwtResponse",
                login.at("/responses/200/content/application~1json/schema/$ref").asText());
        JsonNode creation = pathsNode.path("/api/v1/matches/create").path("post");
        assertEquals("#/components/schemas/CreateMatchRequest",
                creation.at("/requestBody/content/application~1json/schema/$ref").asText());
        assertTrue(creation.at("/security/0/bearerAuth").isArray());
        assertTrue(creation.path("responses").has("401"));
        JsonNode board = pathsNode.path("/api/v1/matches/code/{code}/gameboard").path("get");
        assertEquals("#/components/schemas/GameboardDTO", board.at("/responses/200/content/application~1json/schema/$ref").asText());
        JsonNode move = pathsNode.path("/api/v1/matches/{code}/move").path("put");
        assertEquals("#/components/schemas/Player", move.at("/responses/200/content/application~1json/schema/$ref").asText());
        JsonNode deletion = pathsNode.path("/api/v1/matches/{id}").path("delete");
        assertTrue(deletion.path("responses").has("204"));
        assertFalse(deletion.path("responses").has("200"));
        assertTrue(pathsNode.path("/api/v1/profile/{id}").path("get").at("/security/0/bearerAuth").isArray());
        assertTrue(pathsNode.path("/api/v1/users").path("get").at("/security/0/bearerAuth").isArray());
        assertFalse(pathsNode.path("/api/v1/matches").path("get").has("security"));
        JsonNode sessionSecurity = pathsNode.path("/api/v1/currentuser").path("get").path("security");
        assertTrue(sessionSecurity.isArray());
        assertTrue(sessionSecurity.get(0).has("bearerAuth"));
        assertTrue(sessionSecurity.size() == 2 && sessionSecurity.get(1).isEmpty());
        assertFalse(docs.at("/components/schemas/User/properties").has("password"));
        assertTrue(docs.at("/components/schemas/SignupRequest/properties/password/writeOnly").asBoolean());

        mvc.perform(get("/v3/api-docs.yaml")).andExpect(status().isOk());
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    void matchMutationsRequireTheAppropriateIdentity() throws Exception {
        String creator = signIn("player1", "0wn3r");
        String other = signIn("player2", "0wn3r");
        String admin = signIn("admin1", "4dm1n");
        String code = "openapi-test-match";
        String json = mapper.writeValueAsString(Map.of("name", "API test", "code", code, "isPublic", true));
        int id = read(mvc.perform(post("/api/v1/matches/create").header("Authorization", creator)
                .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()).get("id").asInt();

        mvc.perform(get("/api/v1/matches/code/{code}", code)).andExpect(status().isOk());
        mvc.perform(put("/api/v1/matches/start/{code}", code)).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/v1/matches/{id}", id)).andExpect(status().isUnauthorized());
        mvc.perform(put("/api/v1/matches/code/{id}/edit", id).header("Authorization", other)
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Other name\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/v1/matches/{id}", id).header("Authorization", other))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/matches/{code}/initializeTurn", code).header("Authorization", other))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/v1/matches/start/{code}", code).header("Authorization", other))
                .andExpect(status().isForbidden());

        mvc.perform(put("/api/v1/matches/code/{id}/edit", id).header("Authorization", creator)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Creator edit\",\"statusGame\":\"FINISHED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Creator edit"))
                .andExpect(jsonPath("$.statusGame").value("NOT_STARTED"));
        mvc.perform(put("/api/v1/matches/code/{id}/edit", id).header("Authorization", admin)
                .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Admin edit\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name").value("Admin edit"));
        mvc.perform(put("/api/v1/matches/{code}/addPlayer", code).header("Authorization", other))
                .andExpect(status().isOk()).andExpect(jsonPath("$.success").value(true));
        mvc.perform(put("/api/v1/players/{code}/toggleReady", code).header("Authorization", creator))
                .andExpect(status().isOk());
        mvc.perform(put("/api/v1/players/{code}/toggleReady", code).header("Authorization", other))
                .andExpect(status().isOk());
        mvc.perform(put("/api/v1/matches/{code}/initializeTurn", code).header("Authorization", other))
                .andExpect(status().isOk());
        mvc.perform(put("/api/v1/matches/start/{code}", code).header("Authorization", other))
                .andExpect(status().isOk());
    }

    private JsonNode read(String json) throws Exception {
        return mapper.readTree(json);
    }

    private String signIn(String username, String password) throws Exception {
        String body = mapper.writeValueAsString(Map.of("username", username, "password", password));
        return "Bearer " + read(mvc.perform(post("/api/v1/auth/signin").contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .get("token").asText();
    }
}
