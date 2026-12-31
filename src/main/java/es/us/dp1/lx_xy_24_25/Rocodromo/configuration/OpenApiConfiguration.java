package es.us.dp1.lx_xy_24_25.Rocodromo.configuration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;
import org.springdoc.core.customizers.OpenApiCustomizer;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.security.SecurityRequirement;

@Configuration
@OpenAPIDefinition(
  info =@Info(
    title = "Rocodromo API",
    version = "v1.0",
    contact = @Contact(
      name = "Fabián Robledo", url = "https://github.com/fabrobher/Rocodromo"
    ),
    license = @License(
      name = "MIT", url = "https://github.com/fabrobher/Rocodromo/blob/main/LICENSE"
    ),
    description = "REST API for the Rocódromo web board game. Register or sign in, authorize with a JWT, create or join matches, and manage turns, ropes and climbing."
  ),
  servers = @Server(url = "/", description = "Current application origin"),
  tags = {
    @Tag(name = "Authentication", description = "Registration, sign-in and JWT validation."),
    @Tag(name = "Profiles", description = "View and update the signed-in user's own profile."),
    @Tag(name = "Users", description = "Administrator account and role management."),
    @Tag(name = "Matches", description = "Find, create, configure and delete matches."),
    @Tag(name = "Lobby", description = "Join matches, manage readiness and start the game."),
    @Tag(name = "Gameplay", description = "Turns, equipment, climbing and the final round."),
    @Tag(name = "Session", description = "Session diagnostics.")
  }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    bearerFormat = "JWT",
    scheme = "bearer"
)
public class OpenApiConfiguration {

    @Bean
    OpenApiCustomizer optionalSessionAuthentication() {
        // An empty security requirement means this diagnostic also accepts anonymous requests.
        return api -> api.getPaths().get("/api/v1/currentuser").getGet()
                .addSecurityItem(new SecurityRequirement());
    }
}
