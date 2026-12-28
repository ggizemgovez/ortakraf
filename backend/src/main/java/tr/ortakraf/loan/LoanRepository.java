package tr.ortakraf.loan;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface LoanRepository extends JpaRepository<Loan, Long> {

	/** Locks the row, so that a loan cannot be returned twice at the same moment. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select l from Loan l where l.id = :id")
	Optional<Loan> findForUpdateById(long id);

	@Query("""
			select l from Loan l join fetch l.item i join fetch l.member
			where i.branch.id = :branchId and l.status = tr.ortakraf.loan.LoanStatus.ACTIVE
			order by l.dueDate, l.id
			""")
	List<Loan> findActiveAtBranch(long branchId);

	@Query("""
			select l from Loan l join fetch l.item i join fetch i.branch
			where l.member.id = :memberId and l.status = tr.ortakraf.loan.LoanStatus.ACTIVE
			order by l.dueDate, l.id
			""")
	List<Loan> findActiveOfMember(long memberId);
}
