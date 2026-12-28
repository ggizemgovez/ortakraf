package tr.ortakraf.reservation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

	/** Two date ranges overlap when each one starts before (or on the day) the other one ends. */
	@Query("""
			select count(r) > 0 from Reservation r
			where r.item.id = :itemId
			  and r.status = tr.ortakraf.reservation.ReservationStatus.PENDING
			  and r.startDate <= :end and r.endDate >= :start
			""")
	boolean existsPendingOverlap(long itemId, LocalDate start, LocalDate end);

	@EntityGraph(attributePaths = { "item", "item.branch" })
	List<Reservation> findByMemberIdOrderByStartDateDescIdDesc(long memberId);

	@Query("""
			select r from Reservation r join fetch r.item i join fetch r.member
			where i.branch.id = :branchId
			  and r.status = tr.ortakraf.reservation.ReservationStatus.PENDING
			  and r.endDate >= :today
			order by r.startDate, r.id
			""")
	List<Reservation> findPendingAtBranch(long branchId, LocalDate today);

	/** Locks the row, so that a cancellation and a checkout of the same reservation cannot both succeed. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select r from Reservation r where r.id = :id")
	Optional<Reservation> findForUpdateById(long id);
}
