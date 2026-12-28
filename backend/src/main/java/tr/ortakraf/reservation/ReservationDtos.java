package tr.ortakraf.reservation;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

/** Request and response bodies of the reservation endpoints. */
public final class ReservationDtos {

	private ReservationDtos() {
	}

	public record ReserveRequest(
			@NotNull(message = "Choose an item") Long itemId,
			@NotNull(message = "Choose a start date") LocalDate startDate,
			@NotNull(message = "Choose an end date") LocalDate endDate) {
	}

	public record ReservationDto(Long id, Long itemId, String itemName, String branchName, LocalDate startDate,
			LocalDate endDate, ReservationStatus status) {

		static ReservationDto from(Reservation r) {
			return new ReservationDto(r.getId(), r.getItem().getId(), r.getItem().getName(),
					r.getItem().getBranch().getName(), r.getStartDate(), r.getEndDate(), r.getStatus());
		}
	}
}
