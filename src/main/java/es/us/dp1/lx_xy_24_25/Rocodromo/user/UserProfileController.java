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

@RestController
@RequestMapping("/api/v1/profile")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public MessageResponse getCurrentUser(@AuthenticationPrincipal UserDetailsImpl principal) {
        return new MessageResponse(principal.getId().toString());
    }

    @GetMapping("/{id}")
    public User findById(@PathVariable Integer id, @AuthenticationPrincipal UserDetailsImpl principal) {
        requireOwner(id, principal);
        return userService.findUser(id);
    }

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

    public record ProfileUpdate(String username, String email, Integer number) {
    }
}
