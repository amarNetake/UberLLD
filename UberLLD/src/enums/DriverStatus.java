package enums;

/**
 * DriverStatus is kept separate from Driver entity identity.
 * Driver availability is operational state and is coordinated by DriverAvailabilityManager class.
 */
public enum DriverStatus {
	AVAILABLE,
	BUSY,
	OFFLINE
}
