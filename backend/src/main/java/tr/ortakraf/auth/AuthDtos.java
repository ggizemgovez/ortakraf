package tr.ortakraf.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tr.ortakraf.security.Role;

/** Request and response bodies of the /api/auth endpoints. */
public final class AuthDtos {

	private AuthDtos() {
	}

	/** US-08: full name, phone, e-mail and home branch (plus a password to log in later). */
	public record RegisterRequest(
			@NotBlank @Size(max = 120) String fullName,
			@NotBlank @Pattern(regexp = "^[0-9+() -]{10,20}$", message = "must be a valid phone number") String phoneNumber,
			@NotBlank @Email @Size(max = 160) String email,
			@NotBlank @Size(min = 8, max = 72, message = "must be 8 to 72 characters") String password,
			@NotNull Long homeBranchId) {
	}

	public record LoginRequest(@NotBlank @Email String email, @NotBlank String password) {
	}

	/** The new member as stored: trust score 50 and identity not verified yet. */
	public record MemberResponse(Long id, String fullName, String email, String phoneNumber, int trustScore,
			boolean identityVerified, Long homeBranchId, String homeBranchName) {
	}

	/** Returned after a successful login; the client sends {@code token} as "Authorization: Bearer ...". */
	public record LoginResponse(String token, Role role, String fullName, Long branchId, String branchName) {
	}
}
