package entities;

import java.time.Instant;

import enums.RideRequestStatus;
import enums.RideType;

/**
 * RideRequest is partially mutable.
 * Immutable fields: id, rider, pickup, drop, rideType, createdAt because they define what the rider asked for.
 * Mutable fields: status and acceptedDriverId because allocation progresses asynchronously and multiple drivers may respond.
 * Mutation is synchronized on this object by RideAssignmentManager to avoid two drivers accepting the same request.
 */
public class RideRequest {
	private final String id;
	private final String riderId;
	private final Location pickup;
	private final Location drop;
	private final RideType rideType;
	private final Instant createdAt;
	
	private RideRequestStatus status;
	private String acceptedDriverId;
		
	public RideRequest(String id, String riderId, Location pickup, Location drop, RideType rideType) {
		super();
		this.id = id;
		this.riderId = riderId;
		this.pickup = pickup;
		this.drop = drop;
		this.rideType = rideType;
		this.createdAt = Instant.now();
		this.status = RideRequestStatus.CREATED;
	}


	public String getId() {
		return id;
	}

	public String getRiderId() {
		return riderId;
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

	public Instant getCreatedAt() {
		return createdAt;
	}
	
	public RideRequestStatus getStatus() {
		return status;
	}
	
	//No setter on status here


	public String getAcceptedDriverId() {
		return acceptedDriverId;
	}
	
	//No setter on acceptedDriverId here
	
	public synchronized void markNotifyingDrivers() {
		if(status == RideRequestStatus.CREATED) {
			status = RideRequestStatus.NOTIFYING_DRIVERS;
		}
	}
	
	public synchronized boolean tryAccept(String driverId) {
		if(status == RideRequestStatus.ACCEPTED 
						|| status == RideRequestStatus.CANCELLED 
						|| status == RideRequestStatus.EXPIRED) {
			return false;
		}
		acceptedDriverId = driverId;
		status = RideRequestStatus.ACCEPTED;
		return true;
	}
	
	
	//If no driver accepted within timeout.
	public synchronized void markExpiredIfOpen() {
		if(status == RideRequestStatus.CREATED || status==RideRequestStatus.NOTIFYING_DRIVERS) {
			status = RideRequestStatus.EXPIRED;
		}
	}
	
	//If assigned driver cancels or doesn't move, compensating transaction to assign new driver
	public synchronized void reopenAfterCompensation() {
		acceptedDriverId = null;
		status = RideRequestStatus.NOTIFYING_DRIVERS;
	}
}
