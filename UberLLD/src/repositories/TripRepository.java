package repositories;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

import entities.Trip;

/**
 * TripRepository centralizes trip storage and history queries.
 * History methods are kept here instead of services so services can stay orchestration-focused.
 */
public class TripRepository {
	private final ConcurrentMap<String, Trip> trips = new ConcurrentHashMap<>();
	
	public void save(Trip trip) {
		trips.putIfAbsent(trip.getId(), trip);
	}
	
	public void delete(String tripId) {
		trips.remove(tripId);
	}
	
	public Optional<Trip> findById(String tripId){
		return Optional.ofNullable(trips.get(tripId));
	}
	
	public List<Trip> findByRiderId(String riderId){
		return trips.values()
					.stream()
					.filter(trip -> trip.getRiderId().equals(riderId))
					.collect(Collectors.toList());
	}
	
	public List<Trip> findByDriverId(String driverId){
		return trips.values()
					.stream()
					.filter(trip -> trip.getDriverId().equals(driverId))
					.collect(Collectors.toList());
	}
	
}
