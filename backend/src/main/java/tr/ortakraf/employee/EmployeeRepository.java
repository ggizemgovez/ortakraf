package tr.ortakraf.employee;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	Optional<Employee> findByEmailIgnoreCase(String email);

	boolean existsByBranchId(Long branchId);
}
