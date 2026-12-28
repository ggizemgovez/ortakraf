package tr.ortakraf.loan;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import tr.ortakraf.catalog.Item;
import tr.ortakraf.catalog.ItemCondition;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.employee.Employee;
import tr.ortakraf.member.Member;
import tr.ortakraf.reservation.Reservation;

/** One borrowing of an item by a member, from checkout to return. */
@Entity
public class Loan {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id")
	private Member member;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "item_id")
	private Item item;

	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reservation_id")
	private Reservation reservation;

	@Column(name = "checkout_date", nullable = false)
	private LocalDate checkoutDate;

	@Column(name = "due_date", nullable = false)
	private LocalDate dueDate;

	@Column(name = "return_date")
	private LocalDate returnDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private LoanStatus status;

	@OneToMany(mappedBy = "loan", cascade = CascadeType.PERSIST)
	@OrderBy("id")
	private List<ConditionReport> conditionReports = new ArrayList<>();

	protected Loan() {
	}

	private Loan(Reservation reservation, LocalDate today) {
		this.member = reservation.getMember();
		this.item = reservation.getItem();
		this.reservation = reservation;
		this.checkoutDate = today;
		this.dueDate = reservation.getEndDate();
		this.status = LoanStatus.ACTIVE;
	}

	/**
	 * US-15: the reservation becomes FULFILLED, the item ON_LOAN and an ACTIVE loan starts, due on the last
	 * day of the reservation, with the checkout condition report.
	 */
	public static Loan checkout(Reservation reservation, Employee employee, ItemCondition condition, String notes,
			LocalDate today) {
		reservation.fulfil(today);
		reservation.getItem().handOut();
		Loan loan = new Loan(reservation, today);
		loan.addReport(employee, condition, notes, today);
		return loan;
	}

	/**
	 * US-16: the loan becomes RETURNED and the item AVAILABLE, with a second condition report. A returned
	 * loan cannot be returned again, so a loan never has more than two reports.
	 */
	public void takeBack(Employee employee, ItemCondition condition, String notes, LocalDate today) {
		if (status != LoanStatus.ACTIVE) {
			throw new ApiErrors.Conflict("This loan was already returned");
		}
		status = LoanStatus.RETURNED;
		returnDate = today;
		item.takeBack(condition);
		addReport(employee, condition, notes, today);
	}

	/** Days until the due date; negative when the due date has passed. */
	public long daysLeft(LocalDate today) {
		return ChronoUnit.DAYS.between(today, dueDate);
	}

	/** US-17: the item is still with the member after the due date. */
	public boolean isOverdue(LocalDate today) {
		return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
	}

	private void addReport(Employee employee, ItemCondition condition, String notes, LocalDate today) {
		conditionReports.add(new ConditionReport(this, employee, today, condition, notes));
	}

	public Long getId() {
		return id;
	}

	public Member getMember() {
		return member;
	}

	public Item getItem() {
		return item;
	}

	public Reservation getReservation() {
		return reservation;
	}

	public LocalDate getCheckoutDate() {
		return checkoutDate;
	}

	public LocalDate getDueDate() {
		return dueDate;
	}

	public LocalDate getReturnDate() {
		return returnDate;
	}

	public LoanStatus getStatus() {
		return status;
	}

	public List<ConditionReport> getConditionReports() {
		return List.copyOf(conditionReports);
	}
}
