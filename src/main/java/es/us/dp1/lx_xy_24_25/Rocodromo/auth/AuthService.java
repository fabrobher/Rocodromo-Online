package es.us.dp1.lx_xy_24_25.Rocodromo.auth;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import es.us.dp1.lx_xy_24_25.Rocodromo.auth.payload.request.SignupRequest;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.AuthoritiesService;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.User;
import es.us.dp1.lx_xy_24_25.Rocodromo.user.UserService;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;

@Service
public class AuthService {

	private final AuthoritiesService authoritiesService;
	private final UserService userService;
	

	@Autowired
	public AuthService(AuthoritiesService authoritiesService, UserService userService) {
		this.authoritiesService = authoritiesService;
		this.userService = userService;
	}

	@Transactional
	public void createUser(@Valid SignupRequest request) {
		User user = new User();
		user.setUsername(request.getUsername());
		user.setPassword(request.getPassword());
		user.setNumber(request.getNumber());
		user.setEmail(request.getEmail());

		user.setAuthority(authoritiesService.findByAuthority("PLAYER"));
		userService.saveUser(user);
	}

}
