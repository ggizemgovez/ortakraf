package tr.ortakraf.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

/** T-09.3: the token carries the user's role and branch, and an expired token is rejected. */
class TokenServiceTest {

	private final SecurityConfig config = new SecurityConfig();
	private final JwtProperties properties = new JwtProperties(
			Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes()), Duration.ofHours(1));
	private final SecretKey key = config.jwtSigningKey(properties);
	private final JwtDecoder decoder = config.jwtDecoder(key);

	@Test
	@DisplayName("a valid token is accepted and contains role, user id, name and branch")
	void issuesVerifiableToken() {
		TokenService tokens = new TokenService(config.jwtEncoder(key), properties);

		var jwt = decoder.decode(tokens.issue(Role.EMPLOYEE, 3L, "mehmet@ortakraf.local", "Mehmet Yılmaz", 1L));
		CurrentUser user = CurrentUser.from(jwt);

		assertThat(user.role()).isEqualTo(Role.EMPLOYEE);
		assertThat(user.userId()).isEqualTo(3L);
		assertThat(user.email()).isEqualTo("mehmet@ortakraf.local");
		assertThat(user.fullName()).isEqualTo("Mehmet Yılmaz");
		assertThat(user.branchId()).isEqualTo(1L);
	}

	@Test
	@DisplayName("an expired token is rejected")
	void rejectsExpiredToken() {
		Clock twoHoursAgo = Clock.fixed(Instant.now().minus(Duration.ofHours(2)), ZoneOffset.UTC);
		TokenService tokens = new TokenService(config.jwtEncoder(key), properties, twoHoursAgo);
		String expired = tokens.issue(Role.MEMBER, 7L, "ayse@example.com", "Ayşe Demir", 1L);

		assertThatThrownBy(() -> decoder.decode(expired)).isInstanceOf(JwtException.class);
	}

	@Test
	@DisplayName("a token signed with another key is rejected")
	void rejectsForeignSignature() {
		var otherProperties = new JwtProperties(
				Base64.getEncoder().encodeToString("ffffffffffffffffffffffffffffffff".getBytes()), Duration.ofHours(1));
		var otherKey = config.jwtSigningKey(otherProperties);
		String foreign = new TokenService(config.jwtEncoder(otherKey), otherProperties)
			.issue(Role.EMPLOYEE, 1L, "x@example.com", "X", 1L);

		assertThatThrownBy(() -> decoder.decode(foreign)).isInstanceOf(JwtException.class);
	}
}
