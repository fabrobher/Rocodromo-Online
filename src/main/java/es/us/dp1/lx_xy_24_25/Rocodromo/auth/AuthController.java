package es.us.dp1.lx_xy_24_25.Rocodromo.auth;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.request.LoginRequest;
import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.request.SignupRequest;
import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.response.JwtResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.response.MessageResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.jwt.JwtUtils;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.services.UserDetailsImpl;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserService;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ErrorMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private final AuthenticationManager authenticationManager;
	private final UserService userService;
	private final JwtUtils jwtUtils;
	private final AuthService authService;

	@Autowired
	public AuthController(AuthenticationManager authenticationManager, UserService userService, JwtUtils jwtUtils,
			AuthService authService) {
		this.userService = userService;
		this.jwtUtils = jwtUtils;
		this.authenticationManager = authenticationManager;
		this.authService = authService;
	}

	@Operation(summary = "Sign in", description = "Authenticates a player or administrator and returns their JWT and account information.", tags = "Authentication")
	@ApiResponse(responseCode = "200", description = "Authentication successful", content = @Content(mediaType = "application/json", schema = @Schema(implementation = JwtResponse.class)))
	@ApiResponse(responseCode = "400", description = "Invalid credentials or request", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
	@PostMapping("/signin")
	public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
		try{
			Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));

			SecurityContextHolder.getContext().setAuthentication(authentication);
			String jwt = jwtUtils.generateJwtToken(authentication);

			UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
			List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority())
				.collect(Collectors.toList());

			return ResponseEntity.ok().body(new JwtResponse(jwt, userDetails.getId(), userDetails.getUsername(), roles));
		}catch(BadCredentialsException exception){
			return ResponseEntity.badRequest().body("Bad Credentials!");
		}
	}

	@Operation(summary = "Validate a token", description = "Checks the signature and validity period of the supplied JWT.", tags = "Authentication")
	@ApiResponse(responseCode = "200", description = "Token validity", content = @Content(mediaType = "application/json", schema = @Schema(implementation = Boolean.class)))
	@ApiResponse(responseCode = "400", description = "Missing token parameter", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@GetMapping("/validate")
	public ResponseEntity<Boolean> validateToken(@Parameter(description = "JWT received from sign-in") @RequestParam String token) {
		Boolean isValid = jwtUtils.validateJwtToken(token);
		return ResponseEntity.ok(isValid);
	}

	
	@Operation(summary = "Register a player", description = "Creates a new account with the PLAYER role. Administrator accounts are created from the user management API.", tags = "Authentication")
	@ApiResponse(responseCode = "200", description = "Player registered", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
	@ApiResponse(responseCode = "400", description = "Invalid fields or username already registered", content = @Content(mediaType = "application/json", schema = @Schema(oneOf = {MessageResponse.class, ErrorMessage.class})))
	@ApiResponse(responseCode = "409", description = "Conflict with an existing account", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@PostMapping("/signup")
	public ResponseEntity<MessageResponse> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
		if (userService.existsUser(signUpRequest.getUsername())) {
			return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
		}

		authService.createUser(signUpRequest);
		return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
	}

}
