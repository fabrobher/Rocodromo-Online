package es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SignupRequest {
	
	// User
	@NotBlank
	@Schema(description = "Unique player username", example = "new-player")
	private String username;
	
	@NotBlank
	@Schema(description = "Password for the new player", accessMode = Schema.AccessMode.WRITE_ONLY, example = "your-test-password")
	private String password;

	@NotBlank
	@Schema(description = "Player email", example = "player@example.test")
	private String email;

	@Column(unique = true, name = "phone")
	@Schema(description = "Optional phone number", example = "690000001")
    Integer number;
	
	/* 
	//Owner
	private String city;
	private String address;
	private String telephone;

	*/
}
