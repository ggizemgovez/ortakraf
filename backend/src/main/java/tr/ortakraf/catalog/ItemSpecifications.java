package tr.ortakraf.catalog;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

/** Query building blocks for the catalogue: branch (US-01), category (US-02) and name search (US-03). */
final class ItemSpecifications {

	private ItemSpecifications() {
	}

	static Specification<Item> inBranch(long branchId) {
		return (root, query, cb) -> cb.equal(root.get("branch").get("id"), branchId);
	}

	/** Retired items are no longer part of the collection, so the catalogue hides them. */
	static Specification<Item> notRetired() {
		return (root, query, cb) -> cb.notEqual(root.get("status"), ItemStatus.RETIRED);
	}

	static Specification<Item> inCategory(long categoryId) {
		return (root, query, cb) -> cb.equal(root.get("category").get("id"), categoryId);
	}

	/** Case-insensitive "contains" search on the item name; "drill" finds "Bosch Drill". */
	static Specification<Item> nameContains(String text) {
		String pattern = "%" + text.trim().toLowerCase(Locale.ROOT) + "%";
		return (root, query, cb) -> cb.like(cb.lower(root.get("name")), pattern);
	}
}
