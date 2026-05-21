package strategies;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import entities.Driver;
import entities.RideRequest;
import managers.DriverAvailabilityManager;

/**
 * Stateless ranking would be ideal, but nearest-driver needs current driver locations.
 * We inject DriverAvailabilityManager instead of reaching into repositories so this class remains decoupled from storage.
 */
public class NearestDriverMatchingStrategy implements DriverMatchingStrategy{
	private final DriverAvailabilityManager availabilityManager;

	public NearestDriverMatchingStrategy(DriverAvailabilityManager availabilityManager) {
		this.availabilityManager = availabilityManager;
	}

	@Override
	public List<Driver> rankDrivers(RideRequest request, List<Driver> availableDrivers) {
		List<Driver> ranked = new ArrayList<>(availableDrivers);
		ranked.sort(Comparator.comparingDouble(driver -> 
													availabilityManager.getLocation(driver.getId())
													.map(location -> location.distanceTo(request.getPickup()))
													.orElse(Double.MAX_VALUE)));
		return ranked;
	}
	
}
