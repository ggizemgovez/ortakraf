package tr.ortakraf.catalog;

/** Value of the "status" attribute of Item in the domain model. */
public enum ItemStatus {
	/** On the shelf; it can be reserved. */
	AVAILABLE,
	/** A member has borrowed it. */
	ON_LOAN,
	/** Removed from the collection. */
	RETIRED
}
