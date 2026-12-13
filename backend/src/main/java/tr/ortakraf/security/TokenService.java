package tr.ortakraf.security;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/** Issues the signed login token (JWT) that the client sends with every request (T-09.1). */
@Service
public class TokenService {

	public static final String ISSUER = "ortakraf";
	public static final String CLAIM_ROLES = "roles";
	public static final String CLAIM_USER_ID = "uid";
	public static final String CLAIM_NAME = "name";
	public static final String CLAIM_BRANCH_ID = "branchId";

	private final JwtEncoder encoder;
	private final JwtProperties properties;
	private final Clock clock;

	@Autowired
	public TokenService(JwtEncoder encoder, JwtProperties properties) {
		this(encoder, properties, Clock.systemUTC());
	}

	/** For tests: a fixed clock makes it possible to create an already expired token. */
	TokenService(JwtEncoder encoder, JwtProperties properties, Clock clock) {
		this.encoder = encoder;
		this.properties = properties;
		this.clock = clock;
	}

	/**
	 * @param branchId the home branch of a member or the branch where an employee works
	 */
	public String issue(Role role, long userId, String email, String fullName, long branchId) {
		Instant now = clock.instant();
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.issuer(ISSUER)
			.subject(email)
			.issuedAt(now)
			.expiresAt(now.plus(properties.validity()))
			.claim(CLAIM_ROLES, List.of(role.name()))
			.claim(CLAIM_USER_ID, userId)
			.claim(CLAIM_NAME, fullName)
			.claim(CLAIM_BRANCH_ID, branchId)
			.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
