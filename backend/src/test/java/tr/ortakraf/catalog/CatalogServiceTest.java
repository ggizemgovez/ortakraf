package tr.ortakraf.catalog;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import tr.ortakraf.branch.Branch;
import tr.ortakraf.branch.BranchRepository;
import tr.ortakraf.catalog.CatalogDtos.ItemDto;
import tr.ortakraf.common.ApiErrors;

/**
 * T-01.3, T-02.2, T-03.2, T-04.2: catalogue queries against the real schema and seed data
 * (Flyway V1 + V2) on an H2 database in PostgreSQL mode.
 */
@DataJpaTest
@Import(CatalogService.class)
class CatalogServiceTest {

	private static final long ZAFER = 1L; // branch 1 in the seed data: 12 items, 1 of them ON_LOAN
	private static final long KULTUR = 2L; // branch 2: 8 items, 1 of them RETIRED
	private static final long TOOLS = 1L;

	@Autowired
	CatalogService catalog;
	@Autowired
	ItemRepository items;
	@Autowired
	BranchRepository branches;
	@Autowired
	CategoryRepository categories;

	@Test
	@DisplayName("US-01: only items of the requested branch are returned, with name, category and status")
	void onlyHomeBranchItems() {
		var page = catalog.browse(ZAFER, null, null, 0);

		assertThat(page.totalElements()).isEqualTo(12);
		assertThat(page.content()).allSatisfy(i -> assertThat(i.branch().id()).isEqualTo(ZAFER));
		assertThat(page.content()).extracting(ItemDto::name).contains("Bosch Drill").doesNotContain("Makita Drill");
		assertThat(page.content()).allSatisfy(i -> {
			assertThat(i.category()).isNotNull();
			assertThat(i.status()).isNotNull();
		});
	}

	@Test
	@DisplayName("US-01: retired items are not part of the catalogue")
	void retiredItemsHidden() {
		var page = catalog.browse(KULTUR, null, null, 0);

		assertThat(page.totalElements()).isEqualTo(7);
		assertThat(page.content()).extracting(ItemDto::name).doesNotContain("Table Tennis Set");
	}

	@Test
	@DisplayName("US-01: a branch with more than 20 items is shown page by page")
	void paging() {
		Branch zafer = branches.findById(ZAFER).orElseThrow();
		Category tools = categories.findById(TOOLS).orElseThrow();
		for (int n = 1; n <= 15; n++) {
			items.save(new Item("Extra tool " + n, null, ItemCondition.GOOD, BigDecimal.TEN, ItemStatus.AVAILABLE,
					zafer, tools));
		}

		var first = catalog.browse(ZAFER, null, null, 0);
		var second = catalog.browse(ZAFER, null, null, 1);

		assertThat(first.totalElements()).isEqualTo(27);
		assertThat(first.totalPages()).isEqualTo(2);
		assertThat(first.content()).hasSize(CatalogService.PAGE_SIZE);
		assertThat(second.content()).hasSize(7);
		assertThat(second.content()).extracting(ItemDto::id)
			.doesNotContainAnyElementsOf(first.content().stream().map(ItemDto::id).toList());
	}

	@Test
	@DisplayName("US-02: the category filter returns only items of that category")
	void categoryFilter() {
		var page = catalog.browse(ZAFER, TOOLS, null, 0);

		assertThat(page.totalElements()).isEqualTo(4);
		assertThat(page.content()).allSatisfy(i -> assertThat(i.category().name()).isEqualTo("Tools"));
	}

	@Test
	@DisplayName("US-03: searching \"drill\" finds \"Bosch Drill\" (case-insensitive)")
	void searchIsCaseInsensitive() {
		var page = catalog.browse(ZAFER, null, "drill", 0);

		assertThat(page.content()).extracting(ItemDto::name).containsExactly("Bosch Drill");
	}

	@Test
	@DisplayName("US-03: a search without matches returns an empty list")
	void searchWithoutMatches() {
		var page = catalog.browse(ZAFER, null, "xylophone", 0);

		assertThat(page.content()).isEmpty();
		assertThat(page.totalElements()).isZero();
	}

	@Test
	@DisplayName("US-04: item details contain name, category, condition, deposit, status and branch")
	void itemDetails() {
		long id = catalog.browse(ZAFER, null, "bosch", 0).content().getFirst().id();

		ItemDto drill = catalog.details(id);

		assertThat(drill.name()).isEqualTo("Bosch Drill");
		assertThat(drill.category().name()).isEqualTo("Tools");
		assertThat(drill.condition()).isEqualTo(ItemCondition.GOOD);
		assertThat(drill.depositAmount()).isEqualByComparingTo("400.00");
		assertThat(drill.status()).isEqualTo(ItemStatus.AVAILABLE);
		assertThat(drill.available()).isTrue();
		assertThat(drill.branch().name()).isEqualTo("Zafer Mahallesi Muhtarlığı");
	}

	@Test
	@DisplayName("US-04: an item that is on loan is not available (the Reserve button is disabled)")
	void itemOnLoanIsNotAvailable() {
		long id = catalog.browse(ZAFER, null, "sleeping", 0).content().getFirst().id();

		ItemDto bag = catalog.details(id);

		assertThat(bag.status()).isEqualTo(ItemStatus.ON_LOAN);
		assertThat(bag.available()).isFalse();
	}

	@Test
	@DisplayName("US-04: an unknown item id gives 404")
	void unknownItem() {
		assertThatThrownBy(() -> catalog.details(999_999L)).isInstanceOf(ApiErrors.NotFound.class);
	}
}
