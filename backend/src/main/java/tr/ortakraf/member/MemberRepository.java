package tr.ortakraf.member;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmailIgnoreCase(String email);

	Optional<Member> findByEmailIgnoreCase(String email);
}
