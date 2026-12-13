package tr.ortakraf.employee;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import tr.ortakraf.branch.Branch;

/** A person employed by the municipality to run a branch; works at exactly one branch. */
@Entity
public class Employee {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "full_name", nullable = false)
	private String fullName;

	@Column(nullable = false, unique = true)
	private String email;

	@Column(name = "password_hash", nullable = false)
	private String passwordHash;

	@Column(name = "shift_day", nullable = false)
	private String shiftDay;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "branch_id")
	private Branch branch;

	protected Employee() {
	}

	public Employee(String fullName, String email, String passwordHash, String shiftDay, Branch branch) {
		this.fullName = fullName;
		this.email = email;
		this.passwordHash = passwordHash;
		this.shiftDay = shiftDay;
		this.branch = branch;
	}

	public Long getId() {
		return id;
	}

	public String getFullName() {
		return fullName;
	}

	public String getEmail() {
		return email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public String getShiftDay() {
		return shiftDay;
	}

	public Branch getBranch() {
		return branch;
	}
}
