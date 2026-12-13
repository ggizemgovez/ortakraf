package tr.ortakraf.catalog;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tr.ortakraf.catalog.CatalogDtos.CategoryDto;
import tr.ortakraf.catalog.CatalogDtos.ItemDto;
import tr.ortakraf.catalog.CatalogDtos.PageDto;
import tr.ortakraf.security.CurrentUser;

@RestController
@RequestMapping("/api")
public class CatalogController {

	private final CatalogService catalog;

	public CatalogController(CatalogService catalog) {
		this.catalog = catalog;
	}

	/**
	 * T-01.2, T-02.1, T-03.1: {@code GET /api/items?branchId=&categoryId=&q=&page=}. Without branchId the
	 * items of the logged-in user's own branch are listed.
	 */
	@GetMapping("/items")
	public PageDto<ItemDto> items(@AuthenticationPrincipal Jwt jwt,
			@RequestParam(required = false) Long branchId,
			@RequestParam(required = false) Long categoryId,
			@RequestParam(required = false) String q,
			@RequestParam(defaultValue = "0") int page) {
		long branch = branchId != null ? branchId : CurrentUser.from(jwt).branchId();
		return catalog.browse(branch, categoryId, q, page);
	}

	/** T-04.1: item details; 404 if the item does not exist. */
	@GetMapping("/items/{id}")
	public ItemDto item(@PathVariable long id) {
		return catalog.details(id);
	}

	/** T-02.1: categories for the filter dropdown. */
	@GetMapping("/categories")
	public List<CategoryDto> categories() {
		return catalog.categories();
	}
}
