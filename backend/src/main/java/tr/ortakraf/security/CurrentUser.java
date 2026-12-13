package tr.ortakraf.security;

import org.springframework.security.oauth2.jwt.Jwt;

/** The logged-in user, read from the claims of the verified token. */
public record CurrentUser(long userId, String email, String fullName, Role role, long branchId) {

	public static CurrentUser from(Jwt jwt) {
		String role = jwt.getClaimAsStringList(TokenService.CLAIM_ROLES).getFirst();
		return new CurrentUser(
				((Number) jwt.getClaim(TokenService.CLAIM_USER_ID)).longValue(),
				jwt.getSubject(),
				jwt.getClaimAsString(TokenService.CLAIM_NAME),
				Role.valueOf(role),
				((Number) jwt.getClaim(TokenService.CLAIM_BRANCH_ID)).longValue());
	}
}
