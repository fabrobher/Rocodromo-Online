package es.us.dp1.lx_xy_24_25.Rocodromo.exceptions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.request.ServletWebRequest;

import es.us.dp1.lx_xy_24_25.Rocodromo.matches.Match;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.CurrentRestController;

class ExceptionHandlerControllerTest {

    private final ExceptionHandlerController handler = new ExceptionHandlerController();

    @Test
    void missingRequiredParameterReturnsConsistentBadRequest() throws Exception {
        MockMvcBuilders.standaloneSetup(new CurrentRestController()).setControllerAdvice(handler).build()
                .perform(get("/api/v1/currentuser/path"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.message").value("Invalid request body or parameter value."))
                .andExpect(jsonPath("$.description").value("uri=/api/v1/currentuser/path"));
    }

    @Test
    void legacyResourceOwnershipErrorRetainsBadRequestResponseContract() {
        ServletWebRequest request = new ServletWebRequest(new MockHttpServletRequest("PUT", "/api/v1/matches/10"));
        ResponseEntity<ErrorMessage> response = handler.resourceNotOwnedException(
                new ResourceNotOwnedException(new Match()), request);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatusCode()).isEqualTo(400);
        assertThat(response.getBody().getMessage()).isEqualTo("Match not owned.");
        assertThat(response.getBody().getDescription()).isEqualTo("uri=/api/v1/matches/10");
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }
}
