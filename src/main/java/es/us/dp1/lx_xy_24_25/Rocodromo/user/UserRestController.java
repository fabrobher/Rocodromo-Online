/*
 * Copyright 2002-2013 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package es.us.dp1.lx_xy_24_25.Rocodromo.user;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.response.MessageResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.AccessDeniedException;
import es.us.dp1.lx_xy_24_25.Rocodromo.util.RestPreconditions;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import es.us.dp1.lx_xy_24_25.Rocodromo.configuration.jwt.AuthEntryPointJwt.UnauthorizedResponse;
import es.us.dp1.lx_xy_24_25.Rocodromo.exceptions.ErrorMessage;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
class UserRestController {

	private final UserService userService;
	private final AuthoritiesService authService;

	@Autowired
	public UserRestController(UserService userService, AuthoritiesService authService) {
		this.userService = userService;
		this.authService = authService;
	}

	@Operation(summary = "List users", description = "Administrator only. Returns users, optionally filtered by role.", tags = "Users")
	@ApiResponse(responseCode = "200", description = "Users found", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = User.class))))
	@ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
	@ApiResponse(responseCode = "403", description = "Administrator role required", content = @Content)
	@GetMapping
	public ResponseEntity<List<User>> findAll(@Parameter(description = "Optional role filter", schema = @Schema(allowableValues = {"PLAYER", "ADMIN"})) @RequestParam(required = false) String auth) {
		List<User> res;
		if (auth != null) {
			res = (List<User>) userService.findAllByAuthority(auth);
		} else
			res = (List<User>) userService.findAll();
		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@Operation(summary = "List available roles", description = "Administrator only. Returns the roles available when creating or editing users.", tags = "Users")
	@ApiResponse(responseCode = "200", description = "Available roles", content = @Content(mediaType = "application/json", array = @ArraySchema(schema = @Schema(implementation = Authorities.class))))
	@ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
	@ApiResponse(responseCode = "403", description = "Administrator role required", content = @Content)
	@GetMapping("authorities")
	public ResponseEntity<List<Authorities>> findAllAuths() {
		List<Authorities> res = (List<Authorities>) authService.findAll();
		return new ResponseEntity<>(res, HttpStatus.OK);
	}

	@Operation(summary = "Get user by ID", description = "Administrator only. Returns the requested account.", tags = "Users")
	@ApiResponse(responseCode = "200", description = "Account found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
	@ApiResponse(responseCode = "400", description = "Invalid user ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
	@ApiResponse(responseCode = "403", description = "Administrator role required", content = @Content)
	@ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@GetMapping(value = "{id}")
	public ResponseEntity<User> findById(@PathVariable("id") Integer id) {
		return new ResponseEntity<>(userService.findUser(id), HttpStatus.OK);
	}

	@Operation(summary = "Create a user", description = "Administrator only. Creates a player or another administrator with a BCrypt-encoded password.", tags = "Users")
	@ApiResponse(responseCode = "201", description = "Account created", content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
	@ApiResponse(responseCode = "400", description = "Invalid fields", content = {@Content(mediaType = "text/plain", schema = @Schema(implementation = String.class)), @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class))})
	@ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
	@ApiResponse(responseCode = "403", description = "Administrator role required", content = @Content)
	@ApiResponse(responseCode = "409", description = "Conflict with an existing account", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ResponseEntity<?> create(@RequestBody @Valid AdminUserRequest request) {
		User user = request.toUser();
		if (user.getUsername() == null || user.getUsername().isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Username is required");
		}
		if (user.getPassword() == null || user.getPassword().isBlank()) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Password is required");
		}
		if (user.getEmail() == null || !user.getEmail().contains("@")) {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Valid email is required");
		}
		User savedUser = userService.saveUser(user);
		return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
	}

	@Operation(summary = "Update a user", description = "Administrator only. Changes account details, roles and optionally passwords. A blank password preserves the current password.", tags = "Users")
	@ApiResponse(responseCode = "200", description = "Account updated", content = @Content(mediaType = "application/json", schema = @Schema(implementation = User.class)))
	@ApiResponse(responseCode = "400", description = "Invalid fields", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
	@ApiResponse(responseCode = "403", description = "Administrator role required or last administrator must be retained", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "409", description = "Conflict with an existing account", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@PutMapping(value = "{userId}")
	@ResponseStatus(HttpStatus.OK)
	public ResponseEntity<User> update(@PathVariable("userId") Integer id, @RequestBody @Valid AdminUserRequest request) {
		RestPreconditions.checkNotNull(userService.findUser(id), "User", "ID", id);
		return new ResponseEntity<>(this.userService.updateUser(request.toUser(), id), HttpStatus.OK);
	}

	@Operation(summary = "Delete a user", description = "Administrator only. Deletes another account while ensuring at least one administrator remains.", tags = "Users")
	@ApiResponse(responseCode = "200", description = "Account deleted", content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
	@ApiResponse(responseCode = "400", description = "Invalid user ID", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "401", description = "Missing, invalid or expired JWT", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UnauthorizedResponse.class)))
	@ApiResponse(responseCode = "403", description = "Deletion not permitted", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "404", description = "User not found", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@ApiResponse(responseCode = "409", description = "Conflict with related records", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorMessage.class)))
	@DeleteMapping(value = "{userId}")
	@ResponseStatus(HttpStatus.OK)
	public ResponseEntity<MessageResponse> delete(@PathVariable("userId") int id) {
		RestPreconditions.checkNotNull(userService.findUser(id), "User", "ID", id);
		if (userService.findCurrentUser().getId() != id) {
			userService.deleteUser(id);
			return new ResponseEntity<>(new MessageResponse("User deleted!"), HttpStatus.OK);
		} else
			throw new AccessDeniedException("You can't delete yourself!");
	}

}
