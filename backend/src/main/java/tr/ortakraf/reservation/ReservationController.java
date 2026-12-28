package tr.ortakraf.reservation;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import tr.ortakraf.reservation.ReservationDtos.ReservationDto;
import tr.ortakraf.reservation.ReservationDtos.ReserveRequest;
import tr.ortakraf.security.CurrentUser;

/** Members only (see SecurityConfig). The member is taken from the token, never from the request. */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

	private final ReservationService service;

	public ReservationController(ReservationService service) {
		this.service = service;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReservationDto reserve(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody ReserveRequest request) {
		return service.reserve(CurrentUser.from(jwt).userId(), request);
	}

	@GetMapping
	public List<ReservationDto> mine(@AuthenticationPrincipal Jwt jwt) {
		return service.mine(CurrentUser.from(jwt).userId());
	}

	@PostMapping("/{id}/cancel")
	public ReservationDto cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
		return service.cancel(CurrentUser.from(jwt).userId(), id);
	}
}
