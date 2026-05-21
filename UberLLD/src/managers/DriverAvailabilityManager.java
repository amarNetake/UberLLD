package managers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

import entities.Driver;
import entities.Location;
import enums.DriverStatus;
import enums.RideType;
import repositories.DriverRepository;

/**
 * Manager, not Service: this class owns internal driver state, lifecycle, locking, and resource coordination.
 * Concurrency: each driver has an independent ReentrantLock so accepting one ride does not block all drivers.
 * Race avoided: tryReserveDriver atomically checks AVAILABLE and flips to BUSY under the same driver lock.
 * Entities remain cleaner because mutable operational fields are centralized here.
 */
public class DriverAvailabilityManager {
	
	private static class DriverRuntimeState{
		private final ReentrantLock lock = new ReentrantLock(true);
		private DriverStatus status;
		private Location location;
		
		private DriverRuntimeState(DriverStatus status, Location location) {
			this.status = status;
			this.location = location;
		}
	}
	private final DriverRepository driverRepository;
	
	private final ConcurrentMap<String, DriverRuntimeState> states = new ConcurrentHashMap<>();
	
	public DriverAvailabilityManager(DriverRepository driverRepository) {
		this.driverRepository = driverRepository;
	}
	
	public void markOnline(String driverId, Location location) {
		ensureDriverExists(driverId);
		states.put(driverId, new DriverRuntimeState(DriverStatus.AVAILABLE, location));
	}
	
	public void markOffline(String driverId) {
		DriverRuntimeState state = states.get(driverId);
		if(state == null) {
			return;
		}
		state.lock.lock();
		try {
			state.status = DriverStatus.OFFLINE;
		}finally {
			state.lock.unlock();
		}
	}
	
	public void updateLocation(String driverId, Location location) {
		DriverRuntimeState state = states.get(driverId);
		if(state == null) {
			throw new IllegalArgumentException("Cannot update location for unknown driver state: " + driverId);
		}
		else if(state.status == DriverStatus.OFFLINE) {
			throw new IllegalArgumentException("Driver is not online to keep track or update the location:" + driverId);
		}
		
		state.lock.lock();
		try {
			state.location = location;
		}finally {
			state.lock.unlock();
		}
	}
	
	public List<Driver> findAvailableDrivers(Location pickup, RideType rideType, double radius){
		List<Driver> result = new ArrayList<>();
		for(Driver driver: driverRepository.findAll()) {
			DriverRuntimeState state = states.get(driver.getId());
			if(state==null || driver.supports(rideType)==false) {
				continue;
			}
			state.lock.lock();
			try {
				if(state.status==DriverStatus.AVAILABLE && state.location.distanceTo(pickup) <= radius) {
					result.add(driver);
				}
			}
			finally {
				state.lock.unlock();
			}
		}
		return result;
	}
	
	public boolean tryReserveDriver(String driverId) {
		DriverRuntimeState state = states.get(driverId);
		if(state == null) {
			return false;
		}
		state.lock.lock();
		try {
			if(state.status != DriverStatus.AVAILABLE) {
				return false;
			}
			state.status = DriverStatus.BUSY;
			return true;
		}finally {
			state.lock.unlock();
		}
	}
	
	public void releaseDriver(String driverId) {
		DriverRuntimeState state = states.get(driverId);
		if(state == null) {
			return;
		}
		state.lock.lock();
		try {
			if(state.status == DriverStatus.BUSY) {
				state.status = DriverStatus.AVAILABLE;
			}
		}finally {
			state.lock.unlock();
		}
	}
	
	public Optional<Location> getLocation(String driverId){
		DriverRuntimeState state = states.get(driverId);
		if(state == null) {
			return Optional.empty();
		}
		state.lock.lock();
		try {
			return Optional.ofNullable(state.location);
		}
		finally {
			state.lock.unlock();
		}
	}
	
	private void ensureDriverExists(String driverId) {
		driverRepository.findById(driverId).orElseThrow(()->new IllegalArgumentException("Unknown Driver:"+driverId));
	}
}
