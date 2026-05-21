package services;

import java.util.List;

import entities.Trip;
import repositories.TripRepository;

/**
 * Service because history is a read business use case for riders and drivers.
 * It remains decoupled from storage internals by using TripRepository methods.
 */
public class HistoryService {
	private final TripRepository tripRepository;

	public HistoryService(TripRepository tripRepository) {
		this.tripRepository = tripRepository;
	}
	
	public List<Trip> getRiderTrips(String riderId){
		return tripRepository.findByRiderId(riderId);
	}
	
	public List<Trip> getDriverTrips(String driverId){
		return tripRepository.findByDriverId(driverId);
	}
	
}
