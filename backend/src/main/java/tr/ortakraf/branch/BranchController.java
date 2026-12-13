package tr.ortakraf.branch;

import java.util.List;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Public list of branches; the registration form uses it for the home-branch dropdown (US-08). */
@RestController
@RequestMapping("/api/branches")
public class BranchController {

	private final BranchRepository branches;

	public BranchController(BranchRepository branches) {
		this.branches = branches;
	}

	@GetMapping
	@Transactional(readOnly = true)
	public List<BranchDto> list() {
		return branches.findAllByOrderByNameAsc().stream().map(BranchDto::from).toList();
	}

	public record BranchDto(Long id, String name, String address, String district, String openingHours,
			String municipality) {

		static BranchDto from(Branch b) {
			return new BranchDto(b.getId(), b.getName(), b.getAddress(), b.getDistrict(), b.getOpeningHours(),
					b.getMunicipality().getName());
		}
	}
}
