package tr.ortakraf.catalog;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;

/** Response bodies of the catalogue endpoints. */
public final class CatalogDtos {

	private CatalogDtos() {
	}

	public record CategoryDto(Long id, String name) {
		static CategoryDto from(Category c) {
			return new CategoryDto(c.getId(), c.getName());
		}
	}

	public record BranchSummary(Long id, String name, String address, String district, String openingHours) {
	}

	/** One item card in the catalogue (US-01) or the item details page (US-04). */
	public record ItemDto(Long id, String name, String description, ItemCondition condition,
			BigDecimal depositAmount, ItemStatus status, boolean available, CategoryDto category,
			BranchSummary branch) {

		static ItemDto from(Item i) {
			var b = i.getBranch();
			return new ItemDto(i.getId(), i.getName(), i.getDescription(), i.getCondition(), i.getDepositAmount(),
					i.getStatus(), i.isAvailable(), CategoryDto.from(i.getCategory()),
					new BranchSummary(b.getId(), b.getName(), b.getAddress(), b.getDistrict(), b.getOpeningHours()));
		}
	}

	/** A page of results; the catalogue shows 20 items per page. */
	public record PageDto<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
		static <T> PageDto<T> from(Page<T> p) {
			return new PageDto<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
		}
	}
}
