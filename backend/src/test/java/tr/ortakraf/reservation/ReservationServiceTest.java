package tr.ortakraf.reservation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static tr.ortakraf.support.FixedClock.TODAY;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.catalog.Item;
import tr.ortakraf.catalog.ItemRepository;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.member.Member;
import tr.ortakraf.member.MemberRepository;
import tr.ortakraf.reservation.ReservationDtos.ReservationDto;
import tr.ortakraf.reservation.ReservationDtos.ReserveRequest;
import tr.ortakraf.support.FixedClock;

/** T-13.3: the reservation rules against the real schema and seed data. */
@DataJpaTest
@Import({ ReservationService.class, FixedClock.class })
class ReservationServiceTest {

	@Autowired
	ReservationService service;
	@Autowired
	ReservationRepository reservations;
	@Autowired
	ItemRepository items;
	@Autowired
	MemberRepository members;
	@Autowired
	BranchRepository branches;

	private long ayse;
	private long fatma;
	private long drill;

	@BeforeEach
	void setUp() {
		ayse = member("Ayşe Demir", "ayse@example.com");
		fatma = member("Fatma Kaya", "fatma@example.com");
		drill = itemId("Bosch Drill");
	}

	private long member(String name, String email) {
		return members.save(new Member(name, "+90 532 000 00 00", email, "hash", branches.findById(1L).orElseThrow()))
			.getId();
	}

	private long itemId(String name) {
		return items.findAll().stream().filter(i -> i.getName().equals(name)).map(Item::getId).findFirst().orElseThrow();
	}

	private ReservationDto reserve(long member, LocalDate from, LocalDate to) {
		return service.reserve(member, new ReserveRequest(drill, from, to));
	}

	@Test
	@DisplayName("US-13: valid dates on an available item create a PENDING reservation")
	void createsPendingReservation() {
		ReservationDto dto = reserve(ayse, TODAY, TODAY.plusDays(3));

		assertThat(dto.status()).isEqualTo(ReservationStatus.PENDING);
		assertThat(dto.itemName()).isEqualTo("Bosch Drill");
		Reservation saved = reservations.findById(dto.id()).orElseThrow();
		assertThat(saved.getMember().getId()).isEqualTo(ayse);
		assertThat(saved.getStartDate()).isEqualTo(TODAY);
		assertThat(saved.getEndDate()).isEqualTo(TODAY.plusDays(3));
	}

	@Test
	@DisplayName("US-13: overlapping dates give a conflict, also when only one day is shared")
	void overlapIsRejected() {
		reserve(ayse, TODAY.plusDays(5), TODAY.plusDays(8));

		assertThatThrownBy(() -> reserve(fatma, TODAY.plusDays(6), TODAY.plusDays(7)))
			.isInstanceOf(ApiErrors.Conflict.class);
		assertThatThrownBy(() -> reserve(fatma, TODAY.plusDays(8), TODAY.plusDays(10)))
			.isInstanceOf(ApiErrors.Conflict.class);
		assertThatThrownBy(() -> reserve(fatma, TODAY.plusDays(1), TODAY.plusDays(5)))
			.isInstanceOf(ApiErrors.Conflict.class);
	}

	@Test
	@DisplayName("US-13: dates directly before and after another reservation are free")
	void neighbouringDatesAreFree() {
		reserve(ayse, TODAY.plusDays(5), TODAY.plusDays(8));

		assertThat(reserve(fatma, TODAY.plusDays(1), TODAY.plusDays(4)).id()).isNotNull();
		assertThat(reserve(fatma, TODAY.plusDays(9), TODAY.plusDays(9)).id()).isNotNull();
	}

	@Test
	@DisplayName("US-13: an end date before the start date is rejected")
	void endBeforeStartIsRejected() {
		assertThatThrownBy(() -> reserve(ayse, TODAY.plusDays(3), TODAY.plusDays(2)))
			.isInstanceOf(ApiErrors.BadRequest.class);
		assertThat(reservations.count()).isZero();
	}

	@Test
	@DisplayName("US-13: a start date in the past is rejected")
	void pastStartIsRejected() {
		assertThatThrownBy(() -> reserve(ayse, TODAY.minusDays(1), TODAY.plusDays(2)))
			.isInstanceOf(ApiErrors.BadRequest.class);
	}

	@Test
	@DisplayName("US-13: an item that is on loan cannot be reserved")
	void unavailableItemIsRejected() {
		var request = new ReserveRequest(itemId("Sleeping Bag"), TODAY, TODAY.plusDays(1));

		assertThatThrownBy(() -> service.reserve(ayse, request)).isInstanceOf(ApiErrors.Conflict.class);
	}

	@Test
	@DisplayName("US-14: the member sees only their own reservations, with item, dates and status")
	void listsOwnReservations() {
		reserve(ayse, TODAY, TODAY.plusDays(1));
		reserve(ayse, TODAY.plusDays(5), TODAY.plusDays(6));
		reserve(fatma, TODAY.plusDays(10), TODAY.plusDays(11));

		var mine = service.mine(ayse);

		assertThat(mine).extracting(ReservationDto::startDate).containsExactly(TODAY.plusDays(5), TODAY);
		assertThat(mine).allSatisfy(r -> {
			assertThat(r.itemName()).isEqualTo("Bosch Drill");
			assertThat(r.status()).isEqualTo(ReservationStatus.PENDING);
		});
	}

	@Test
	@DisplayName("US-14: cancelling a PENDING reservation makes it CANCELLED and frees the dates")
	void cancelFreesTheDates() {
		long id = reserve(ayse, TODAY, TODAY.plusDays(3)).id();

		assertThat(service.cancel(ayse, id).status()).isEqualTo(ReservationStatus.CANCELLED);

		assertThat(reserve(fatma, TODAY, TODAY.plusDays(3)).status()).isEqualTo(ReservationStatus.PENDING);
	}

	@Test
	@DisplayName("US-14: a reservation that is already cancelled cannot be cancelled again")
	void cancelTwiceIsRejected() {
		long id = reserve(ayse, TODAY, TODAY.plusDays(3)).id();
		service.cancel(ayse, id);

		assertThatThrownBy(() -> service.cancel(ayse, id)).isInstanceOf(ApiErrors.Conflict.class);
	}

	@Test
	@DisplayName("US-14: another member's reservation cannot be cancelled")
	void cannotCancelOthers() {
		long id = reserve(ayse, TODAY, TODAY.plusDays(3)).id();

		assertThatThrownBy(() -> service.cancel(fatma, id)).isInstanceOf(ApiErrors.NotFound.class);
		assertThat(reservations.findById(id).orElseThrow().isPending()).isTrue();
	}
}
