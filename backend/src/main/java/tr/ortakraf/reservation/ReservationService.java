package tr.ortakraf.reservation;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.ortakraf.catalog.Item;
import tr.ortakraf.catalog.ItemRepository;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.member.MemberRepository;
import tr.ortakraf.reservation.ReservationDtos.ReservationDto;
import tr.ortakraf.reservation.ReservationDtos.ReserveRequest;

/** Reservations of a member: reserve an item for a date range (US-13), see and cancel them (US-14). */
@Service
public class ReservationService {

	private final ReservationRepository reservations;
	private final ItemRepository items;
	private final MemberRepository members;
	private final Clock clock;

	public ReservationService(ReservationRepository reservations, ItemRepository items, MemberRepository members,
			Clock clock) {
		this.reservations = reservations;
		this.items = items;
		this.members = members;
		this.clock = clock;
	}

	/**
	 * Creates a PENDING reservation. The item row is locked first, so two members who reserve the same
	 * item at the same moment are handled one after the other and cannot both get the same dates.
	 */
	@Transactional
	public ReservationDto reserve(long memberId, ReserveRequest request) {
		if (request.endDate().isBefore(request.startDate())) {
			throw new ApiErrors.BadRequest("The end date cannot be before the start date");
		}
		if (request.startDate().isBefore(LocalDate.now(clock))) {
			throw new ApiErrors.BadRequest("The start date cannot be in the past");
		}
		Item item = items.findForUpdateById(request.itemId())
			.orElseThrow(() -> new ApiErrors.NotFound("Item " + request.itemId() + " was not found"));
		if (!item.isAvailable()) {
			throw new ApiErrors.Conflict("This item is not available");
		}
		if (reservations.existsPendingOverlap(item.getId(), request.startDate(), request.endDate())) {
			throw new ApiErrors.Conflict("This item is already reserved for these dates");
		}
		var member = members.findById(memberId)
			.orElseThrow(() -> new ApiErrors.NotFound("Member " + memberId + " was not found"));
		return ReservationDto.from(
				reservations.save(new Reservation(member, item, request.startDate(), request.endDate())));
	}

	@Transactional(readOnly = true)
	public List<ReservationDto> mine(long memberId) {
		return reservations.findByMemberIdOrderByStartDateDescIdDesc(memberId).stream()
			.map(ReservationDto::from)
			.toList();
	}

	/** Another member's reservation answers 404, so nobody can find out which ids exist. */
	@Transactional
	public ReservationDto cancel(long memberId, long reservationId) {
		Reservation reservation = reservations.findForUpdateById(reservationId)
			.filter(r -> r.getMember().getId() == memberId)
			.orElseThrow(() -> new ApiErrors.NotFound("Reservation " + reservationId + " was not found"));
		reservation.cancel();
		return ReservationDto.from(reservation);
	}
}
