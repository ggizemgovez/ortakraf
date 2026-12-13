package tr.ortakraf.auth;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.ortakraf.auth.AuthDtos.LoginRequest;
import tr.ortakraf.auth.AuthDtos.LoginResponse;
import tr.ortakraf.auth.AuthDtos.MemberResponse;
import tr.ortakraf.auth.AuthDtos.RegisterRequest;
import tr.ortakraf.branch.Branch;
import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.member.Member;
import tr.ortakraf.member.MemberRepository;
import tr.ortakraf.security.Role;
import tr.ortakraf.security.TokenService;

/** Registration of members (US-08) and login of members (US-09) and employees (US-10). */
@Service
public class AuthService {

	private final MemberRepository members;
	private final EmployeeRepository employees;
	private final BranchRepository branches;
	private final PasswordEncoder passwordEncoder;
	private final TokenService tokens;

	public AuthService(MemberRepository members, EmployeeRepository employees, BranchRepository branches,
			PasswordEncoder passwordEncoder, TokenService tokens) {
		this.members = members;
		this.employees = employees;
		this.branches = branches;
		this.passwordEncoder = passwordEncoder;
		this.tokens = tokens;
	}

	@Transactional
	public MemberResponse register(RegisterRequest request) {
		String email = normalise(request.email());
		if (members.existsByEmailIgnoreCase(email)) {
			throw new ApiErrors.Conflict("This e-mail is already registered");
		}
		Branch homeBranch = branches.findById(request.homeBranchId())
			.orElseThrow(() -> new ApiErrors.BadRequest("Home branch " + request.homeBranchId() + " does not exist"));
		Member member = new Member(request.fullName().trim(), request.phoneNumber().trim(), email,
				passwordEncoder.encode(request.password()), homeBranch);
		Member saved = members.save(member);
		return new MemberResponse(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getPhoneNumber(),
				saved.getTrustScore(), saved.isIdentityVerified(), homeBranch.getId(), homeBranch.getName());
	}

	/**
	 * Members and employees log in through the same form. The answer for a wrong password and for an
	 * unknown e-mail is the same, so the API does not reveal which e-mail addresses exist.
	 */
	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		String email = normalise(request.email());

		Optional<Member> member = members.findByEmailIgnoreCase(email);
		if (member.isPresent() && passwordEncoder.matches(request.password(), member.get().getPasswordHash())) {
			Member m = member.get();
			Branch branch = m.getHomeBranch();
			String token = tokens.issue(Role.MEMBER, m.getId(), m.getEmail(), m.getFullName(), branch.getId());
			return new LoginResponse(token, Role.MEMBER, m.getFullName(), branch.getId(), branch.getName());
		}

		Optional<Employee> employee = employees.findByEmailIgnoreCase(email);
		if (employee.isPresent() && passwordEncoder.matches(request.password(), employee.get().getPasswordHash())) {
			Employee e = employee.get();
			Branch branch = e.getBranch();
			String token = tokens.issue(Role.EMPLOYEE, e.getId(), e.getEmail(), e.getFullName(), branch.getId());
			return new LoginResponse(token, Role.EMPLOYEE, e.getFullName(), branch.getId(), branch.getName());
		}

		throw new ApiErrors.InvalidCredentials();
	}

	private static String normalise(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
