package tr.ortakraf.catalog;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tr.ortakraf.catalog.CatalogDtos.CategoryDto;
import tr.ortakraf.catalog.CatalogDtos.ItemDto;
import tr.ortakraf.catalog.CatalogDtos.PageDto;
import tr.ortakraf.common.ApiErrors;

/** The item catalogue: browse (US-01), filter by category (US-02), search (US-03), details (US-04). */
@Service
public class CatalogService {

	public static final int PAGE_SIZE = 20;

	private final ItemRepository items;
	private final CategoryRepository categories;

	public CatalogService(ItemRepository items, CategoryRepository categories) {
		this.items = items;
		this.categories = categories;
	}

	/**
	 * @param branchId   the branch whose items are listed (the member's home branch by default)
	 * @param categoryId optional category filter
	 * @param search     optional, case-insensitive part of the item name
	 * @param page       zero-based page number
	 */
	@Transactional(readOnly = true)
	public PageDto<ItemDto> browse(long branchId, Long categoryId, String search, int page) {
		Specification<Item> spec = ItemSpecifications.inBranch(branchId).and(ItemSpecifications.notRetired());
		if (categoryId != null) {
			spec = spec.and(ItemSpecifications.inCategory(categoryId));
		}
		if (search != null && !search.isBlank()) {
			spec = spec.and(ItemSpecifications.nameContains(search));
		}
		var pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("name").ascending().and(Sort.by("id")));
		return PageDto.from(items.findAll(spec, pageable).map(ItemDto::from));
	}

	@Transactional(readOnly = true)
	public ItemDto details(long itemId) {
		return items.findWithBranchAndCategoryById(itemId)
			.map(ItemDto::from)
			.orElseThrow(() -> new ApiErrors.NotFound("Item " + itemId + " was not found"));
	}

	@Transactional(readOnly = true)
	public List<CategoryDto> categories() {
		return categories.findAllByOrderByNameAsc().stream().map(CategoryDto::from).toList();
	}
}
