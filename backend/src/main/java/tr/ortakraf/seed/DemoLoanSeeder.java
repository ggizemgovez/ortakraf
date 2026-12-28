package tr.ortakraf.seed;

import java.time.Clock;
import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import tr.ortakraf.catalog.Item;
import tr.ortakraf.catalog.ItemRepository;
import tr.ortakraf.catalog.ItemStatus;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.loan.Loan;
import tr.ortakraf.loan.LoanRepository;
import tr.ortakraf.member.Member;
import tr.ortakraf.member.MemberRepository;
import tr.ortakraf.reservation.Reservation;
import tr.ortakraf.reservation.ReservationRepository;

/**
 * T-17.4: demo data for US-17. A loan becomes overdue only after days have passed, so the overdue view
 * cannot be shown with loans made today. This creates a demo member who still has the sleeping bag, which
 * the sample catalogue already shows as ON_LOAN, three days after its due date. It runs once, after
 * {@link DevDataSeeder}, and uses the same test password.
 */
@Component
@Order
@ConditionalOnProperty(name = "ortakraf.seed.employees-enabled", havingValue = "true")
public class DemoLoanSeeder implements ApplicationRunner {

	static final String DEMO_EMAIL = "demo.member@ortakraf.local";
	private static final String DEMO_ITEM = "Sleeping Bag";

	private static final Logger log = LoggerFactory.getLogger(DemoLoanSeeder.class);

	private final MemberRepository members;
	private final EmployeeRepository employees;
	private final ItemRepository items;
	private final ReservationRepository reservations;
	private final LoanRepository loans;
	private final PasswordEncoder passwordEncoder;
	private final Clock clock;
	private final String password;

	public DemoLoanSeeder(MemberRepository members, EmployeeRepository employees, ItemRepository items,
			ReservationRepository reservations, LoanRepository loans, PasswordEncoder passwordEncoder, Clock clock,
			@Value("${ortakraf.seed.employee-password:}") String password) {
		this.members = members;
		this.employees = employees;
		this.items = items;
		this.reservations = reservations;
		this.loans = loans;
		this.passwordEncoder = passwordEncoder;
		this.clock = clock;
		this.password = password;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (password == null || password.isBlank() || members.existsByEmailIgnoreCase(DEMO_EMAIL)) {
			return;
		}
		Item item = items.findAll().stream()
			.filter(i -> i.getName().equals(DEMO_ITEM) && i.getStatus() == ItemStatus.ON_LOAN)
			.findFirst().orElse(null);
		Employee employee = item == null ? null : employees.findAll().stream()
			.filter(e -> e.getBranch().getId().equals(item.getBranch().getId()))
			.findFirst().orElse(null);
		if (employee == null) {
			return;
		}
		Member member = members.save(new Member("Demo Member", "+90 555 000 00 00", DEMO_EMAIL,
				passwordEncoder.encode(password), item.getBranch()));
		LocalDate due = LocalDate.now(clock).minusDays(3);
		LocalDate pickedUp = due.minusDays(4);
		Reservation reservation = reservations.save(new Reservation(member, item, pickedUp, due));
		// The sample catalogue has the item ON_LOAN without a loan; put it back first so that the normal
		// checkout rules apply.
		item.takeBack(item.getCondition());
		loans.save(Loan.checkout(reservation, employee, item.getCondition(), "Demo data", pickedUp));
		log.info("Seeded an overdue loan of '{}' for {}", DEMO_ITEM, DEMO_EMAIL);
	}
}
