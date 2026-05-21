package repositories;

import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import entities.Rider;

/**
 * Repository centralizes rider storage and lookup.
 * It uses ConcurrentHashMap because services/managers may read riders while requests are created in parallel.
 * The repository stays small and data-focused; it does not contain allocation business rules.
 */
public class RiderRepository {
	private final ConcurrentHashMap<String, Rider> riders = new ConcurrentHashMap<>();
	
	public void save(Rider rider) {
		riders.putIfAbsent(rider.getId(), rider);
	}
	
	public Optional<Rider> findById(String riderId) {
		return Optional.ofNullable(riders.get(riderId));
	}
	
	public Collection<Rider> findAll(){
		return riders.values();
	}
	
}
