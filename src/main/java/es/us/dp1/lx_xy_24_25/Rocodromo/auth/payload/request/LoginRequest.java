package es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.request;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
	
	@NotBlank
	@Schema(description = "Account username", example = "test-player")
	private String username;

	@NotBlank
	@Schema(description = "Account password", accessMode = Schema.AccessMode.WRITE_ONLY, example = "your-test-password")
	private String password;

}
