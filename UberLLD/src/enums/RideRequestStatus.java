package enums;

/**
 * Request life-cycle is intentionally smaller than TripStatus.
 * A request exists before a trip; once accepted, TripStatus takes over the actual ride life-cycle.
 * 
 */
public enum RideRequestStatus {
	CREATED,
	NOTIFYING_DRIVERS,
	ACCEPTED,
	CANCELLED,
	EXPIRED
}