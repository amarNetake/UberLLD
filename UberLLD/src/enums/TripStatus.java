package enums;

/**
 * TripStatus models the state machine after a driver accepts.
 * The TripLifecycleManager enforces valid transitions so callers cannot jump directly from CREATED to ENDED.
 */
public enum TripStatus {
	CREATED,
	DRIVER_ASSIGNED,
	STARTED,
	ENDED,
	CANCELLED
}
