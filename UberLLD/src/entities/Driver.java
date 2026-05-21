package entities;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import enums.RideType;

/**
 * Driver is immutable for profile data: id, name, phone, and supported ride types.
 * Mutable operational fields such as current location and availability are deliberately not stored here;
 * DriverAvailabilityManager owns them because it handles locking, lifecycle, and race conditions.
 */
public class Driver {
	private final String id;
	private final String name;
	private final String phone;
	private final Set<RideType> supportedRideTypes;
	
	public Driver(String id, String name, String phone, Set<RideType> supportedRideTypes) {
		this.id = id;
		this.name = Objects.requireNonNull(name);
		this.phone = Objects.requireNonNull(phone);
		this.supportedRideTypes = Collections.unmodifiableSet(new HashSet<>(supportedRideTypes));
	}

	public String getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getPhone() {
		return phone;
	}

	public Set<RideType> getSupportedRideTypes() {
		return supportedRideTypes;
	}
	
	public boolean supports(RideType rideType) {
		return supportedRideTypes.contains(rideType);
	}
}
