package tr.ortakraf.desk;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.loan.LoanDtos.CheckoutRequest;
import tr.ortakraf.loan.LoanDtos.DeskLoanDto;
import tr.ortakraf.loan.LoanDtos.DeskReservationDto;
import tr.ortakraf.loan.LoanDtos.ReturnRequest;
import tr.ortakraf.loan.LoanService;
import tr.ortakraf.security.CurrentUser;

/**
 * The branch desk for employees (US-10). Only users with the EMPLOYEE role reach it; members get 403
 * (see SecurityConfig). Checkout (US-15) and return (US-16) are handled by {@link LoanService}.
 */
@RestController
@RequestMapping("/api/desk")
public class DeskController {

	private final BranchRepository branches;
	private final LoanService loans;

	public DeskController(BranchRepository branches, LoanService loans) {
		this.branches = branches;
		this.loans = loans;
	}

	@GetMapping("/menu")
	@Transactional(readOnly = true)
	public DeskMenu menu(@AuthenticationPrincipal Jwt jwt) {
		CurrentUser employee = CurrentUser.from(jwt);
		String branchName = branches.findById(employee.branchId()).map(b -> b.getName()).orElse("?");
		return new DeskMenu(employee.fullName(), branchName, List.of(
				new DeskAction("checkout", "Checkout", true),
				new DeskAction("return", "Return", true)));
	}

	@GetMapping("/reservations")
	public List<DeskReservationDto> pendingReservations(@AuthenticationPrincipal Jwt jwt) {
		return loans.pendingReservations(CurrentUser.from(jwt).branchId());
	}

	@PostMapping("/checkouts")
	@ResponseStatus(HttpStatus.CREATED)
	public DeskLoanDto checkout(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CheckoutRequest request) {
		return loans.checkout(CurrentUser.from(jwt).userId(), request);
	}

	@GetMapping("/loans")
	public List<DeskLoanDto> activeLoans(@AuthenticationPrincipal Jwt jwt) {
		return loans.activeLoans(CurrentUser.from(jwt).branchId());
	}

	@PostMapping("/loans/{id}/return")
	public DeskLoanDto takeBack(@AuthenticationPrincipal Jwt jwt, @PathVariable long id,
			@Valid @RequestBody ReturnRequest request) {
		return loans.takeBack(CurrentUser.from(jwt).userId(), id, request);
	}

	/** {@code enabled} is false for an action that cannot be used. */
	public record DeskAction(String id, String label, boolean enabled) {
	}

	public record DeskMenu(String employeeName, String branchName, List<DeskAction> actions) {
	}
}
