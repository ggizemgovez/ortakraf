package tr.ortakraf.branch;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/** A physical pickup point (for example a room in a muhtarlık), operated by one municipality. */
@Entity
public class Branch {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String name;

	@Column(nullable = false)
	private String address;

	@Column(nullable = false)
	private String district;

	@Column(name = "opening_hours", nullable = false)
	private String openingHours;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "municipality_id")
	private Municipality municipality;

	protected Branch() {
	}

	public Branch(String name, String address, String district, String openingHours, Municipality municipality) {
		this.name = name;
		this.address = address;
		this.district = district;
		this.openingHours = openingHours;
		this.municipality = municipality;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getAddress() {
		return address;
	}

	public String getDistrict() {
		return district;
	}

	public String getOpeningHours() {
		return openingHours;
	}

	public Municipality getMunicipality() {
		return municipality;
	}
}
