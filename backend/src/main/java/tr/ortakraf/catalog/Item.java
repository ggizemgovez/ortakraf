package tr.ortakraf.catalog;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import tr.ortakraf.branch.Branch;
import tr.ortakraf.common.ApiErrors;

/** A physical object that can be borrowed. It is held by exactly one branch and belongs to one category. */
@Entity
public class Item {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	private String description;

	@Enumerated(EnumType.STRING)
	@Column(name = "item_condition", nullable = false)
	private ItemCondition condition;

	@Column(name = "deposit_amount", nullable = false, precision = 10, scale = 2)
	private BigDecimal depositAmount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ItemStatus status;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "branch_id")
	private Branch branch;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "category_id")
	private Category category;

	protected Item() {
	}

	public Item(String name, String description, ItemCondition condition, BigDecimal depositAmount,
			ItemStatus status, Branch branch, Category category) {
		this.name = name;
		this.description = description;
		this.condition = condition;
		this.depositAmount = depositAmount;
		this.status = status;
		this.branch = branch;
		this.category = category;
	}

	/** Only items on the shelf can be reserved (US-04: the "Reserve" button is disabled otherwise). */
	public boolean isAvailable() {
		return status == ItemStatus.AVAILABLE;
	}

	/** US-15: the item leaves the shelf. */
	public void handOut() {
		if (!isAvailable()) {
			throw new ApiErrors.Conflict("This item is not available");
		}
		status = ItemStatus.ON_LOAN;
	}

	/** US-16: the item is back on the shelf, in the condition the employee reported. */
	public void takeBack(ItemCondition reported) {
		status = ItemStatus.AVAILABLE;
		condition = reported;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public ItemCondition getCondition() {
		return condition;
	}

	public BigDecimal getDepositAmount() {
		return depositAmount;
	}

	public ItemStatus getStatus() {
		return status;
	}

	public Branch getBranch() {
		return branch;
	}

	public Category getCategory() {
		return category;
	}
}
