package tr.ortakraf.loan;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.ortakraf.catalog.Item;
import tr.ortakraf.catalog.ItemRepository;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.employee.EmployeeRepository;
import tr.ortakraf.loan.LoanDtos.CheckoutRequest;
import tr.ortakraf.loan.LoanDtos.DeskLoanDto;
import tr.ortakraf.loan.LoanDtos.DeskReservationDto;
import tr.ortakraf.loan.LoanDtos.MyLoanDto;
import tr.ortakraf.loan.LoanDtos.ReturnRequest;
import tr.ortakraf.reservation.Reservation;
import tr.ortakraf.reservation.ReservationRepository;

/** Checkout (US-15) and return (US-16) at the branch desk, and the member's own loans (US-17). An employee works only with the items of their own branch. */
@Service
public class LoanService {

	private final LoanRepository loans;
	private final ReservationRepository reservations;
	private final ItemRepository items;
	private final EmployeeRepository employees;
	private final Clock clock;

	public LoanService(LoanRepository loans, ReservationRepository reservations, ItemRepository items,
			EmployeeRepository employees, Clock clock) {
		this.loans = loans;
		this.reservations = reservations;
		this.items = items;
		this.employees = employees;
		this.clock = clock;
	}

	/** Pending reservations of the branch whose last day has not passed yet, the earliest first. */
	@Transactional(readOnly = true)
	public List<DeskReservationDto> pendingReservations(long branchId) {
		LocalDate today = LocalDate.now(clock);
		return reservations.findPendingAtBranch(branchId, today).stream()
			.map(r -> DeskReservationDto.from(r, today))
			.toList();
	}

	@Transactional
	public DeskLoanDto checkout(long employeeId, CheckoutRequest request) {
		Employee employee = employee(employeeId);
		Reservation reservation = reservations.findForUpdateById(request.reservationId())
			.orElseThrow(() -> reservationNotFound(request.reservationId()));
		// Lock the item before reading it, so that its status cannot be out of date.
		Item item = items.findForUpdateById(reservation.getItem().getId()).orElseThrow();
		if (!worksAtBranchOf(employee, item)) {
			throw reservationNotFound(request.reservationId());
		}
		Loan loan = Loan.checkout(reservation, employee, request.condition(), trimToNull(request.notes()),
				LocalDate.now(clock));
		return DeskLoanDto.from(loans.save(loan));
	}

	/** Active loans of the branch, the earliest due date first. */
	@Transactional(readOnly = true)
	public List<DeskLoanDto> activeLoans(long branchId) {
		return loans.findActiveAtBranch(branchId).stream().map(DeskLoanDto::from).toList();
	}

	@Transactional
	public DeskLoanDto takeBack(long employeeId, long loanId, ReturnRequest request) {
		Employee employee = employee(employeeId);
		Loan loan = loans.findForUpdateById(loanId)
			.filter(l -> worksAtBranchOf(employee, l.getItem()))
			.orElseThrow(() -> new ApiErrors.NotFound("Loan " + loanId + " was not found at this branch"));
		loan.takeBack(employee, request.condition(), trimToNull(request.notes()), LocalDate.now(clock));
		return DeskLoanDto.from(loan);
	}

	/** US-17: the member's active loans, the earliest due date first. */
	@Transactional(readOnly = true)
	public List<MyLoanDto> mine(long memberId) {
		LocalDate today = LocalDate.now(clock);
		return loans.findActiveOfMember(memberId).stream().map(l -> MyLoanDto.from(l, today)).toList();
	}

	private Employee employee(long id) {
		return employees.findById(id).orElseThrow(() -> new ApiErrors.NotFound("Employee " + id + " was not found"));
	}

	private static boolean worksAtBranchOf(Employee employee, Item item) {
		return employee.getBranch().getId().equals(item.getBranch().getId());
	}

	private static ApiErrors.NotFound reservationNotFound(long id) {
		return new ApiErrors.NotFound("Reservation " + id + " was not found at this branch");
	}

	private static String trimToNull(String text) {
		return text == null || text.isBlank() ? null : text.trim();
	}
}
