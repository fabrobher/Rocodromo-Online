package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.response.MessageResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.services.UserDetailsImpl;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.AccessDeniedException;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.jwt.AuthEntryPointJwt.UnauthorizedResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ErrorMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/v1/profile")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Get current profile ID", description = "Returns the ID of the authenticated user's profile as a message.", tags = "Profiles", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Current account ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @GetMapping
    public MessageResponse getCurrentUser(@AuthenticationPrincipal UserDetailsImpl principal) {
        return new MessageResponse(principal.getId().toString());
    }

    @Operation(summary = "View own profile", description = "Returns the authenticated user's account. Access to another person's profile is denied.", tags = "Profiles", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Profile found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
    @ApiResponse(responseCode = "400", description = "Invalid profile ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "The profile belongs to another user", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Profile not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @GetMapping("/{id}")
    public User findById(@PathVariable Integer id, @AuthenticationPrincipal UserDetailsImpl principal) {
        requireOwner(id, principal);
        return userService.findUser(id);
    }

    @Operation(summary = "Edit own profile", description = "Updates the authenticated user's username, email and phone. Roles and passwords are managed through the administrator API.", tags = "Profiles", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "200", description = "Profile updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
    @ApiResponse(responseCode = "403", description = "The profile belongs to another user", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "404", description = "Profile not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @ApiResponse(responseCode = "409", description = "Conflict with an existing account", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
    @PutMapping("/{id}")
    public User update(@PathVariable Integer id, @AuthenticationPrincipal UserDetailsImpl principal,
            @RequestBody ProfileUpdate request) {
        requireOwner(id, principal);
        User changes = new User();
        changes.setUsername(request.username());
        changes.setEmail(request.email());
        changes.setNumber(request.number());
        return userService.updateUser(changes, id);
    }

    private void requireOwner(Integer id, UserDetailsImpl principal) {
        if (principal == null || !id.equals(principal.getId())) {
            throw new AccessDeniedException("You can only access your own profile.");
        }
    }

    public record ProfileUpdate(
            @Schema(example = "player1", description = "New username") String username,
            @Schema(example = "player@example.test", description = "New email") String email,
            @Schema(example = "690000001", description = "New phone number") Integer number) {
    }
}
