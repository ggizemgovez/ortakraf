package tr.ortakraf.catalog;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

	@Override
	@EntityGraph(attributePaths = { "branch", "category" })
	Page<Item> findAll(Specification<Item> spec, Pageable pageable);

	@EntityGraph(attributePaths = { "branch", "category" })
	Optional<Item> findWithBranchAndCategoryById(Long id);

	/** Locks the item row until the transaction ends, so that reserving, checkout and return cannot overtake each other. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select i from Item i where i.id = :id")
	Optional<Item> findForUpdateById(long id);
}
