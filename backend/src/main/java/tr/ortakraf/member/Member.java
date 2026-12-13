package tr.ortakraf.member;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import tr.ortakraf.branch.Branch;

/**
 * A person who borrows items. A new member starts with trust score 50 and an unverified identity (US-08);
 * the identity is verified later by an employee after the e-Devlet check (US-11).
 */
@Entity
public class Member {

	public static final int INITIAL_TRUST_SCORE = 50;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "full_name", nullable = false)
	private String fullName;

	@Column(name = "phone_number", nullable = false)
	private String phoneNumber;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash;

	@Column(name = "trust_score", nullable = false)
	private int trustScore;

	@Column(name = "identity_verified", nullable = false)
	private boolean identityVerified;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "home_branch_id")
	private Branch homeBranch;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected Member() {
	}

	public Member(String fullName, String phoneNumber, String email, String passwordHash, Branch homeBranch) {
		this.fullName = fullName;
		this.phoneNumber = phoneNumber;
		this.email = email;
		this.passwordHash = passwordHash;
		this.homeBranch = homeBranch;
		this.trustScore = INITIAL_TRUST_SCORE;
		this.identityVerified = false;
		this.createdAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public String getEmail() {
		return email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public int getTrustScore() {
		return trustScore;
	}

	public boolean isIdentityVerified() {
		return identityVerified;
	}

	public Branch getHomeBranch() {
		return homeBranch;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
