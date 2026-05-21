package entities;

import java.time.Instant;

import enums.RideType;
import enums.TripStatus;

/**
 * Trip is partially mutable because trip status changes over time.
 * Immutable fields define the trip contract after acceptance. Mutable status/timestamps are protected by 
 * synchronized methods so start/end operations cannot interleave incorrectly for the same trip.
 */
public class Trip {
	private final String id;
	private final String requestId;
	private final String riderId;
	private final String driverId;
	private final Location pickup;
	private final Location drop;
	private final RideType rideType;
	private final double fare;
	private TripStatus status;
	private Instant startedAt;
	private Instant endedAt;
	
	public Trip(String id, String requestId, String riderId, String driverId, Location pickup, Location drop,
			RideType rideType, double fare) {

		this.id = id;
		this.requestId = requestId;
		this.riderId = riderId;
		this.driverId = driverId;
		this.pickup = pickup;
		this.drop = drop;
		this.rideType = rideType;
		this.fare = fare;
		this.status = TripStatus.DRIVER_ASSIGNED;
	}

	public String getId() {
		return id;
	}

	public String getRequestId() {
		return requestId;
	}

	public String getRiderId() {
		return riderId;
	}

	public String getDriverId() {
		return driverId;
	}

	public Location getPickup() {
		return pickup;
	}

	public Location getDrop() {
		return drop;
	}

	public RideType getRideType() {
		return rideType;
	}

	public double getFare() {
		return fare;
	}
	
	public synchronized TripStatus getStatus() {
		return status;
	}
	
	public synchronized void start() {
		if(this.status != TripStatus.DRIVER_ASSIGNED) {
			throw new IllegalStateException("Trip can start only after driver assignment. Current status: "+status);
		}
		this.status = TripStatus.STARTED;
		this.startedAt = Instant.now();
	}
	
	public synchronized void end() {
		if(this.status != TripStatus.STARTED) {
			throw new IllegalStateException("Trip can end only after it was started. Current status: "+status);
		}
		this.status = TripStatus.ENDED;
		this.endedAt = Instant.now();
	}
	
	public synchronized Instant getStartedAt() {
		return this.startedAt;
	}

	public synchronized Instant getEndedAt() {
		return this.endedAt;
	}
	
}
