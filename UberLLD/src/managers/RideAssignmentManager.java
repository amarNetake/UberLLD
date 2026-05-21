package managers;

import java.util.List;

import entities.Driver;
import entities.RideRequest;
import services.NotificationService;
import strategies.DriverMatchingStrategy;

/**
 * Manager because it coordinates allocation state and prevents multiple acceptances.
 * Flow: find nearby eligible drivers, rank them, notify several drivers, and reserve the first valid accepter.
 * Request locking is done inside RideRequest.tryAccept; driver locking is done inside DriverAvailabilityManager.
 * Edge cases handled: no nearby drivers, driver accepts after another driver, driver went busy/offline before accepting.
 */
public class RideAssignmentManager {
	private final DriverAvailabilityManager availabilityManager;
	private final DriverMatchingStrategy matchingStrategy;
	private final NotificationService notificationService;
	private final double searchRadius;
	public RideAssignmentManager(DriverAvailabilityManager availabilityManager, DriverMatchingStrategy matchingStrategy,
			NotificationService notificationService, double searchRadius) {
		this.availabilityManager = availabilityManager;
		this.matchingStrategy = matchingStrategy;
		this.notificationService = notificationService;
		this.searchRadius = searchRadius;
	}
	
	public List<Driver> notifyNearbyDrivers(RideRequest request){
		request.markNotifyingDrivers();
		List<Driver> availableDrivers = availabilityManager.findAvailableDrivers(request.getPickup(), 
																				 request.getRideType(), 
																				 searchRadius);
		List<Driver> rankedDrivers = matchingStrategy.rankDrivers(request, availableDrivers);
		for(Driver driver : rankedDrivers) {
			notificationService.notifyAsync(driver.getId(), "Ride Request" + request.getId() + " is available");
		}
		if(rankedDrivers.isEmpty()) {
			request.markExpiredIfOpen();
		}
		return rankedDrivers;
	}

	public boolean acceptRide(RideRequest request, String driverId) {
		boolean reserved = availabilityManager.tryReserveDriver(driverId);
		if(reserved==false) {
			return false;
		}
		boolean accepted = request.tryAccept(driverId);
		if(accepted==false) {
			availabilityManager.releaseDriver(driverId);
		}
		return accepted;
	}

	public void compensateFailedTripCreation(RideRequest request, String driverId) {
		availabilityManager.releaseDriver(driverId);
		request.reopenAfterCompensation();
	}
}
