package tr.ortakraf.reservation;

import java.time.Instant;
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
import tr.ortakraf.catalog.Item;
import tr.ortakraf.common.ApiErrors;
import tr.ortakraf.member.Member;

/** A member's booking of one item for a date range; both days are included. */
@Entity
public class Reservation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id")
	private Member member;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "item_id")
	private Item item;

	@Column(name = "start_date", nullable = false)
	private LocalDate startDate;

	@Column(name = "end_date", nullable = false)
	private LocalDate endDate;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private ReservationStatus status;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	protected Reservation() {
	}

	/** A new reservation is always PENDING. */
	public Reservation(Member member, Item item, LocalDate startDate, LocalDate endDate) {
		this.member = member;
		this.item = item;
		this.startDate = startDate;
		this.endDate = endDate;
		this.status = ReservationStatus.PENDING;
		this.createdAt = Instant.now();
	}

	public boolean isPending() {
		return status == ReservationStatus.PENDING;
	}

	/** US-14: only a reservation that was not picked up yet can be cancelled. */
	public void cancel() {
		if (!isPending()) {
			throw new ApiErrors.Conflict("Only a pending reservation can be cancelled");
		}
		status = ReservationStatus.CANCELLED;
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

	public LocalDate getStartDate() {
		return startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public ReservationStatus getStatus() {
		return status;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}
}
