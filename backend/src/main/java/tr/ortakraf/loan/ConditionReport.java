package tr.ortakraf.loan;

import java.time.LocalDate;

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
import tr.ortakraf.catalog.ItemCondition;
import tr.ortakraf.employee.Employee;

/** The state of the item, written by an employee at checkout or at return. Created only by its {@link Loan}. */
@Entity
public class ConditionReport {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "loan_id")
	private Loan loan;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "employee_id")
	private Employee employee;

	@Column(name = "report_date", nullable = false)
	private LocalDate reportDate;

	@Enumerated(EnumType.STRING)
	@Column(name = "report_condition", nullable = false)
	private ItemCondition condition;

	private String notes;

	protected ConditionReport() {
	}

	ConditionReport(Loan loan, Employee employee, LocalDate reportDate, ItemCondition condition, String notes) {
		this.loan = loan;
		this.employee = employee;
		this.reportDate = reportDate;
		this.condition = condition;
		this.notes = notes;
	}

	public Long getId() {
		return id;
	}

	public Employee getEmployee() {
		return employee;
	}

	public LocalDate getReportDate() {
		return reportDate;
	}

	public ItemCondition getCondition() {
		return condition;
	}

	public String getNotes() {
		return notes;
	}
}
