package services;

import java.util.UUID;

import entities.Location;
import entities.RideRequest;
import entities.Trip;
import enums.RideType;
import managers.RideAssignmentManager;
import repositories.RideRequestRepository;
import repositories.RiderRepository;
import repositories.TripRepository;
import strategies.FareStrategy;

/**
 * Service because it orchestrates the rider-facing business workflow:
 * create request, ask allocation manager to notify drivers, accept a driver, create a trip, and notify rider.
 * It does not own locking; RideAssignmentManager and DriverAvailabilityManager own concurrency/resource coordination.
 * Compensating transaction: if driver reservation succeeds but trip persistence fails, release the driver and reopen request.
 */
public class RideService {
	private final RiderRepository riderRepository;
	private final RideRequestRepository rideRequestRepository;
	private final TripRepository tripRepository;
	private final RideAssignmentManager assignmentManager;
	private final FareStrategy fareStrategy;
	private final NotificationService notificationService;
	
	public RideService(RiderRepository riderRepository, RideRequestRepository rideRequestRepository,
			TripRepository tripRepository, RideAssignmentManager assignmentManager, FareStrategy fareStrategy,
			NotificationService notificationService) {
		this.riderRepository = riderRepository;
		this.rideRequestRepository = rideRequestRepository;
		this.tripRepository = tripRepository;
		this.assignmentManager = assignmentManager;
		this.fareStrategy = fareStrategy;
		this.notificationService = notificationService;
	}
	
	public RideRequest requestRide(String riderId, Location pickup, Location drop, RideType rideType) {
		riderRepository.findById(riderId).orElseThrow(() -> new IllegalArgumentException("Unknown Rider: " + riderId));
		RideRequest request = new RideRequest("REQ-" + UUID.randomUUID().toString(),
											  riderId,
											  pickup,
											  drop,
											  rideType);
		rideRequestRepository.save(request);
		assignmentManager.notifyNearbyDrivers(request);
		return request;
	}

	//To process the acceptance request from the driver by the system
	public Trip acceptRide(String requestId, String driverId) {
		RideRequest request = rideRequestRepository.findById(requestId)
													.orElseThrow(() -> new IllegalArgumentException("Unknown Request"+requestId));
		boolean accepted = assignmentManager.acceptRide(request, driverId);
		if(accepted == false) {
			throw new IllegalStateException("Ride request is unavailable or driver cannot accept.");
		}
		String tripId = "TRIP-" + UUID.randomUUID().toString();
		double fare = fareStrategy.calculateFare(request.getPickup(),request.getDrop(), request.getRideType());
		Trip trip = new Trip(tripId, 
							 request.getId(),
							 request.getRiderId(),
							 driverId,
							 request.getPickup(),
							 request.getDrop(),
							 request.getRideType(),
							 fare);
		try {
			tripRepository.save(trip);
			notificationService.notifyAsync(request.getRiderId(),"Driver "+driverId+" accepted request "+requestId);
			return trip;
		}
		catch(RuntimeException ex){
			assignmentManager.compensateFailedTripCreation(request, driverId);
			throw ex;
		}
	}
}
