package tr.ortakraf.loan;

import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tr.ortakraf.catalog.ItemCondition;
import tr.ortakraf.reservation.Reservation;

/** Request and response bodies of the checkout, return and loan endpoints. */
public final class LoanDtos {

	private LoanDtos() {
	}

	public record CheckoutRequest(
			@NotNull(message = "Choose a reservation") Long reservationId,
			@NotNull(message = "Choose the condition") ItemCondition condition,
			@Size(max = 500, message = "At most 500 characters") String notes) {
	}

	public record ReturnRequest(
			@NotNull(message = "Choose the condition") ItemCondition condition,
			@Size(max = 500, message = "At most 500 characters") String notes) {
	}

	/** A pending reservation at the desk; {@code ready} means that it can be picked up today. */
	public record DeskReservationDto(Long id, String memberName, String itemName, ItemCondition itemCondition,
			LocalDate startDate, LocalDate endDate, boolean ready) {

		static DeskReservationDto from(Reservation r, LocalDate today) {
			return new DeskReservationDto(r.getId(), r.getMember().getFullName(), r.getItem().getName(),
					r.getItem().getCondition(), r.getStartDate(), r.getEndDate(),
					r.canBePickedUpOn(today) && r.getItem().isAvailable());
		}
	}

	/** An active loan as the member sees it. */
	public record MyLoanDto(Long id, Long itemId, String itemName, String branchName, LocalDate checkoutDate,
			LocalDate dueDate, long daysLeft, boolean overdue) {

		static MyLoanDto from(Loan l, LocalDate today) {
			return new MyLoanDto(l.getId(), l.getItem().getId(), l.getItem().getName(),
					l.getItem().getBranch().getName(), l.getCheckoutDate(), l.getDueDate(), l.daysLeft(today),
					l.isOverdue(today));
		}
	}

	public record DeskLoanDto(Long id, String memberName, String itemName, ItemCondition itemCondition,
			LocalDate checkoutDate, LocalDate dueDate, LocalDate returnDate, LoanStatus status) {

		static DeskLoanDto from(Loan l) {
			return new DeskLoanDto(l.getId(), l.getMember().getFullName(), l.getItem().getName(),
					l.getItem().getCondition(), l.getCheckoutDate(), l.getDueDate(), l.getReturnDate(), l.getStatus());
		}
	}
}
