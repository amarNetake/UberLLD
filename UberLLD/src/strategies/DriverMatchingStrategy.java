package strategies;

import java.util.List;

import entities.Driver;
import entities.RideRequest;

/**
 * Strategy pattern: driver ranking can evolve from nearest-driver to ETA, rating, acceptance score, surge zones, etc.
 * The manager owns allocation locking; this strategy only ranks already-eligible drivers.
 */
public interface DriverMatchingStrategy {
	List<Driver> rankDrivers(RideRequest request, List<Driver> availableDrivers);
}
