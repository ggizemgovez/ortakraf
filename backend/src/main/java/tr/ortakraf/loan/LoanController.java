package tr.ortakraf.loan;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import tr.ortakraf.loan.LoanDtos.MyLoanDto;
import tr.ortakraf.security.CurrentUser;

/** Members only (see SecurityConfig). The desk side of loans is in DeskController. */
@RestController
@RequestMapping("/api/loans")
public class LoanController {

	private final LoanService service;

	public LoanController(LoanService service) {
		this.service = service;
	}

	@GetMapping
	public List<MyLoanDto> mine(@AuthenticationPrincipal Jwt jwt) {
		return service.mine(CurrentUser.from(jwt).userId());
	}
}
