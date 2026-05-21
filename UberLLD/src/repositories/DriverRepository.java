package repositories;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import entities.Driver;

/**
 * Repository stores driver profile data only.
 * Driver online/offline/busy state is intentionally not here because it needs locking and allocation guarantees,
 * which belong in DriverAvailabilityManager.
 */
public class DriverRepository {
	private final ConcurrentHashMap<String, Driver> drivers = new ConcurrentHashMap<>();
	
	public void save(Driver driver) {
		drivers.putIfAbsent(driver.getId(), driver);
	}
	
	public Optional<Driver> findById(String driverId){
		return Optional.ofNullable(drivers.get(driverId));
	}
	
	public Collection<Driver> findAll(){
		return drivers.values();
	}
}
