package tr.ortakraf.loan;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static tr.ortakraf.support.FixedClock.TODAY;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.catalog.Item;
import tr.ortakraf.catalog.ItemCondition;
import tr.ortakraf.catalog.ItemRepository;
import tr.ortakraf.catalog.ItemStatus;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.loan.LoanDtos.CheckoutRequest;
import tr.ortakraf.loan.LoanDtos.DeskLoanDto;
import tr.ortakraf.loan.LoanDtos.DeskReservationDto;
import tr.ortakraf.loan.LoanDtos.MyLoanDto;
import tr.ortakraf.loan.LoanDtos.ReturnRequest;
import tr.ortakraf.member.Member;
import tr.ortakraf.member.MemberRepository;
import tr.ortakraf.reservation.ReservationDtos.ReserveRequest;
import tr.ortakraf.reservation.ReservationRepository;
import tr.ortakraf.reservation.ReservationService;
import tr.ortakraf.reservation.ReservationStatus;
import tr.ortakraf.support.FixedClock;
import tr.ortakraf.support.FixedClock.MutableClock;

/** T-15.3, T-16.2, T-17.2: the desk rules against the real schema and seed data. */
@DataJpaTest
@Import({ LoanService.class, ReservationService.class, FixedClock.class })
class LoanServiceTest {

	@Autowired
	LoanService service;
	@Autowired
	ReservationService reservationService;
	@Autowired
	LoanRepository loans;
	@Autowired
	ReservationRepository reservations;
	@Autowired
	ItemRepository items;
	@Autowired
	MemberRepository members;
	@Autowired
	EmployeeRepository employees;
	@Autowired
	BranchRepository branches;
	@Autowired
	MutableClock clock;
	@Autowired
	TestEntityManager em;

	private long ayse;
	private long mehmet;
	private long zeynep;
	private long drill;

	@BeforeEach
	void setUp() {
		clock.setToday(TODAY);
		var zafer = branches.findById(1L).orElseThrow();
		ayse = members.save(new Member("Ayşe Demir", "+90 532 000 00 00", "ayse@example.com", "hash", zafer)).getId();
		mehmet = employees.save(new Employee("Mehmet Yılmaz", "mehmet@ortakraf.local", "hash", "Tuesday", zafer)).getId();
		zeynep = employees.save(new Employee("Zeynep Kaya", "zeynep@ortakraf.local", "hash", "Monday",
				branches.findById(2L).orElseThrow())).getId();
		drill = items.findAll().stream().filter(i -> i.getName().equals("Bosch Drill")).map(Item::getId).findFirst()
			.orElseThrow();
	}

	private long reserve(int fromDay, int toDay) {
		return reservationService.reserve(ayse, new ReserveRequest(drill, TODAY.plusDays(fromDay), TODAY.plusDays(toDay)))
			.id();
	}

	private DeskLoanDto checkout(long employee, long reservation) {
		return service.checkout(employee, new CheckoutRequest(reservation, ItemCondition.GOOD, "  two batteries "));
	}

	/** Writes everything to the database and reads it back, so that the test sees what was really stored. */
	private Loan stored(long loanId) {
		em.flush();
		em.clear();
		return loans.findById(loanId).orElseThrow();
	}

	@Test
	@DisplayName("US-15: checkout creates an ACTIVE loan, fulfils the reservation and puts the item ON_LOAN")
	void checkoutStartsLoan() {
		long reservation = reserve(0, 3);

		Loan loan = stored(checkout(mehmet, reservation).id());

		assertThat(loan.getStatus()).isEqualTo(LoanStatus.ACTIVE);
		assertThat(loan.getCheckoutDate()).isEqualTo(TODAY);
		assertThat(loan.getDueDate()).isEqualTo(TODAY.plusDays(3));
		assertThat(loan.getReturnDate()).isNull();
		assertThat(loan.getMember().getId()).isEqualTo(ayse);
		assertThat(loan.getReservation().getStatus()).isEqualTo(ReservationStatus.FULFILLED);
		assertThat(loan.getItem().getStatus()).isEqualTo(ItemStatus.ON_LOAN);
	}

	@Test
	@DisplayName("US-15: the condition report is saved with condition and notes under the employee's name")
	void checkoutSavesConditionReport() {
		Loan loan = stored(checkout(mehmet, reserve(0, 3)).id());

		assertThat(loan.getConditionReports()).singleElement().satisfies(report -> {
			assertThat(report.getCondition()).isEqualTo(ItemCondition.GOOD);
			assertThat(report.getNotes()).isEqualTo("two batteries");
			assertThat(report.getReportDate()).isEqualTo(TODAY);
			assertThat(report.getEmployee().getFullName()).isEqualTo("Mehmet Yılmaz");
		});
	}

	@Test
	@DisplayName("US-15: a reservation can be checked out only once, and not after it was cancelled")
	void onlyPendingReservations() {
		long first = reserve(0, 3);
		checkout(mehmet, first);
		assertThatThrownBy(() -> checkout(mehmet, first)).isInstanceOf(ApiErrors.Conflict.class);

		long cancelled = cancelledReservationOfAnotherItem();
		assertThatThrownBy(() -> checkout(mehmet, cancelled)).isInstanceOf(ApiErrors.Conflict.class);
	}

	private long cancelledReservationOfAnotherItem() {
		long ladder = items.findAll().stream().filter(i -> i.getName().startsWith("Ladder")).findFirst().orElseThrow()
			.getId();
		long id = reservationService.reserve(ayse, new ReserveRequest(ladder, TODAY, TODAY.plusDays(1))).id();
		reservationService.cancel(ayse, id);
		return id;
	}

	@Test
	@DisplayName("US-15: the item can be picked up only on the reserved days")
	void onlyOnReservedDays() {
		long reservation = reserve(2, 4);

		assertThatThrownBy(() -> checkout(mehmet, reservation)).isInstanceOf(ApiErrors.Conflict.class);
		clock.setToday(TODAY.plusDays(5));
		assertThatThrownBy(() -> checkout(mehmet, reservation)).isInstanceOf(ApiErrors.Conflict.class);
		clock.setToday(TODAY.plusDays(4));
		assertThat(checkout(mehmet, reservation).dueDate()).isEqualTo(TODAY.plusDays(4));
	}

	@Test
	@DisplayName("US-15: an employee sees and hands out only the reservations of their own branch")
	void onlyOwnBranch() {
		long reservation = reserve(0, 3);

		assertThat(service.pendingReservations(1L)).extracting(DeskReservationDto::id).containsExactly(reservation);
		assertThat(service.pendingReservations(2L)).isEmpty();
		assertThatThrownBy(() -> checkout(zeynep, reservation)).isInstanceOf(ApiErrors.NotFound.class);
		assertThat(loans.count()).isZero();
	}

	@Test
	@DisplayName("US-15: the desk list marks which reservations can be picked up today")
	void deskListMarksReady() {
		reserve(0, 1);
		reserve(5, 6);

		assertThat(service.pendingReservations(1L)).extracting(DeskReservationDto::ready).containsExactly(true, false);
	}

	private DeskLoanDto takeBack(long employee, long loan) {
		return service.takeBack(employee, loan, new ReturnRequest(ItemCondition.FAIR, "scratch on the case"));
	}

	@Test
	@DisplayName("US-16: the return sets the return date, the loan RETURNED and the item AVAILABLE")
	void returnEndsLoan() {
		long id = checkout(mehmet, reserve(0, 3)).id();
		em.flush();
		clock.setToday(TODAY.plusDays(2));

		takeBack(mehmet, id);

		Loan loan = stored(id);
		assertThat(loan.getStatus()).isEqualTo(LoanStatus.RETURNED);
		assertThat(loan.getReturnDate()).isEqualTo(TODAY.plusDays(2));
		assertThat(loan.getItem().getStatus()).isEqualTo(ItemStatus.AVAILABLE);
		assertThat(loan.getItem().getCondition()).isEqualTo(ItemCondition.FAIR);
		assertThat(service.activeLoans(1L)).isEmpty();
	}

	@Test
	@DisplayName("US-16: the return saves a second condition report, and there is never a third one")
	void returnSavesSecondReport() {
		long id = checkout(mehmet, reserve(0, 3)).id();
		takeBack(mehmet, id);

		assertThatThrownBy(() -> takeBack(mehmet, id)).isInstanceOf(ApiErrors.Conflict.class);

		assertThat(stored(id).getConditionReports()).extracting(ConditionReport::getCondition)
			.containsExactly(ItemCondition.GOOD, ItemCondition.FAIR);
	}

	@Test
	@DisplayName("US-16: an employee sees and takes back only the loans of their own branch")
	void returnOnlyOwnBranch() {
		long id = checkout(mehmet, reserve(0, 3)).id();

		assertThat(service.activeLoans(1L)).extracting(DeskLoanDto::id).containsExactly(id);
		assertThat(service.activeLoans(2L)).isEmpty();
		assertThatThrownBy(() -> takeBack(zeynep, id)).isInstanceOf(ApiErrors.NotFound.class);
	}

	@Test
	@DisplayName("US-16: after the return the item can be reserved again")
	void itemCanBeReservedAgain() {
		takeBack(mehmet, checkout(mehmet, reserve(0, 3)).id());

		assertThat(reserve(0, 1)).isPositive();
	}

	@Test
	@DisplayName("US-17: my loans shows the item, the due date and the days left")
	void myLoansShowsDaysLeft() {
		checkout(mehmet, reserve(0, 3));

		assertThat(service.mine(ayse)).singleElement().satisfies(loan -> {
			assertThat(loan.itemName()).isEqualTo("Bosch Drill");
			assertThat(loan.dueDate()).isEqualTo(TODAY.plusDays(3));
			assertThat(loan.daysLeft()).isEqualTo(3);
			assertThat(loan.overdue()).isFalse();
		});
	}

	@Test
	@DisplayName("US-17: a loan is not overdue on its due date, but is from the next day on")
	void overdueAfterDueDate() {
		checkout(mehmet, reserve(0, 3));

		clock.setToday(TODAY.plusDays(3));
		assertThat(service.mine(ayse)).extracting(MyLoanDto::overdue).containsExactly(false);
		clock.setToday(TODAY.plusDays(4));
		assertThat(service.mine(ayse)).extracting(MyLoanDto::overdue).containsExactly(true);
		assertThat(service.mine(ayse)).extracting(MyLoanDto::daysLeft).containsExactly(-1L);
	}

	@Test
	@DisplayName("US-17: returned loans and the loans of other members are not listed")
	void onlyOwnActiveLoans() {
		long id = checkout(mehmet, reserve(0, 3)).id();
		long other = members.save(new Member("Fatma Kaya", "+90 532 000 00 01", "fatma@example.com", "hash",
				branches.findById(1L).orElseThrow())).getId();

		assertThat(service.mine(other)).isEmpty();
		takeBack(mehmet, id);
		em.flush();
		assertThat(service.mine(ayse)).isEmpty();
	}
}
