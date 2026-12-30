package es.us.dp1.lx_xy_24_25.Rocodromo.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.request.SignupRequest;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserService;

@SpringBootTest
class AuthServiceTests {

    @Autowired
    private AuthService authService;
    @Autowired
    private UserService userService;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    @Transactional
    void shouldCreatePlayerWithEncodedPassword() {
        SignupRequest request = new SignupRequest();
        request.setUsername("playertest");
        request.setPassword("test-password");
        request.setEmail("playertest@example.test");

        authService.createUser(request);

        User user = userService.findUser(request.getUsername());
        assertEquals("PLAYER", user.getAuthority().getAuthority());
        assertTrue(passwordEncoder.matches(request.getPassword(), user.getPassword()));
    }
}
