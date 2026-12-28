package tr.ortakraf.reservation;

import java.time.LocalDate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

	/** Two date ranges overlap when each one starts before (or on the day) the other one ends. */
	@Query("""
			select count(r) > 0 from Reservation r
			where r.item.id = :itemId
			  and r.status = tr.ortakraf.reservation.ReservationStatus.PENDING
			  and r.startDate <= :end and r.endDate >= :start
			""")
	boolean existsPendingOverlap(long itemId, LocalDate start, LocalDate end);
}
