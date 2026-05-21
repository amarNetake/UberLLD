package repositories;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import entities.RideRequest;

/**
 * Repository stores ride requests so rider/driver flows can query the same request object.
 * The mutable status is guarded inside RideRequest and coordinated by the manager.
 */
public class RideRequestRepository {
	
	private final ConcurrentMap<String, RideRequest> requests = new ConcurrentHashMap<>();
	
	public void save(RideRequest rideRequest) {
		requests.putIfAbsent(rideRequest.getId(), rideRequest);
	}
	
	public Optional<RideRequest> findById(String requestId){
		return Optional.ofNullable(requests.get(requestId));
	}
}
