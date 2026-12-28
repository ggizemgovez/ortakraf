package tr.ortakraf.seed;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;

/**
 * T-00.5: creates one employee per branch, because the domain model requires at least one employee
 * at every branch. Passwords must be BCrypt-hashed, so this runs in Java instead of a Flyway SQL file.
 * The test password comes from ORTAKRAF_SEED_EMPLOYEE_PASSWORD in .env.local.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@ConditionalOnProperty(name = "ortakraf.seed.employees-enabled", havingValue = "true")
public class DevDataSeeder implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

	private final BranchRepository branches;
	private final EmployeeRepository employees;
	private final PasswordEncoder passwordEncoder;
	private final String password;

	public DevDataSeeder(BranchRepository branches, EmployeeRepository employees, PasswordEncoder passwordEncoder,
			@Value("${ortakraf.seed.employee-password:}") String password) {
		this.branches = branches;
		this.employees = employees;
		this.passwordEncoder = passwordEncoder;
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (password == null || password.isBlank()) {
			log.warn("No seed employee password set; skipping employee seed data");
			return;
		}
		String hash = passwordEncoder.encode(password);
		seed(1L, "Mehmet Yılmaz", "mehmet@ortakraf.local", "Tuesday, Saturday", hash);
		seed(2L, "Zeynep Kaya", "zeynep@ortakraf.local", "Monday – Friday", hash);
	}

	private void seed(long branchId, String name, String email, String shiftDay, String hash) {
		if (employees.existsByBranchId(branchId) || employees.findByEmailIgnoreCase(email).isPresent()) {
			return;
		}
		branches.findById(branchId).ifPresent(branch -> {
			employees.save(new Employee(name, email, hash, shiftDay, branch));
			log.info("Seeded employee {} at branch {}", email, branch.getName());
		});
	}
}
