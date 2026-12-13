package tr.ortakraf.desk;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.security.CurrentUser;

/**
 * The branch desk for employees (US-10). Only users with the EMPLOYEE role reach it; members get 403
 * (see SecurityConfig). Checkout and return themselves are built in Sprint 2 (US-15, US-16).
 */
@RestController
@RequestMapping("/api/desk")
public class DeskController {

	private final BranchRepository branches;

	public DeskController(BranchRepository branches) {
		this.branches = branches;
	}

	@GetMapping("/menu")
	@Transactional(readOnly = true)
	public DeskMenu menu(@AuthenticationPrincipal Jwt jwt) {
		CurrentUser employee = CurrentUser.from(jwt);
		String branchName = branches.findById(employee.branchId()).map(b -> b.getName()).orElse("?");
		return new DeskMenu(employee.fullName(), branchName, List.of(
				new DeskAction("checkout", "Checkout", false),
				new DeskAction("return", "Return", false)));
	}

	/** {@code enabled} is false until the action is built in Sprint 2. */
	public record DeskAction(String id, String label, boolean enabled) {
	}

	public record DeskMenu(String employeeName, String branchName, List<DeskAction> actions) {
	}
}
