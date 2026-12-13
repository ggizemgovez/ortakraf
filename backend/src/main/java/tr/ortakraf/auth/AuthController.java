package tr.ortakraf.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tr.ortakraf.auth.AuthDtos.LoginRequest;
import tr.ortakraf.auth.AuthDtos.LoginResponse;
import tr.ortakraf.auth.AuthDtos.MemberResponse;
import tr.ortakraf.auth.AuthDtos.RegisterRequest;
import tr.ortakraf.security.CurrentUser;

@RestController
@RequestMapping("/api")
public class AuthController {

	private final AuthService auth;

	public AuthController(AuthService auth) {
		this.auth = auth;
	}

	/** US-08 Register (T-08.2). */
	@PostMapping("/auth/register")
	@ResponseStatus(HttpStatus.CREATED)
	public MemberResponse register(@Valid @RequestBody RegisterRequest request) {
		return auth.register(request);
	}

	/** US-09 / US-10 Login (T-09.2): returns the token and the role. */
	@PostMapping("/auth/login")
	public LoginResponse login(@Valid @RequestBody LoginRequest request) {
		return auth.login(request);
	}

	/** Who is logged in; the web client uses it after a page reload. */
	@GetMapping("/me")
	public CurrentUser me(@AuthenticationPrincipal Jwt jwt) {
		return CurrentUser.from(jwt);
	}
}
