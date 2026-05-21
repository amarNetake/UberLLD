package strategies;

import entities.Location;
import enums.RideType;

/**
 * Strategy pattern: pricing changes often, so RideService depends on this interface instead of a concrete formula.
 * Implementations should be stateless because stateless behavior classes are easier to share, test, and replace.
 */
public interface FareStrategy {
	
	double calculateFare(Location pickup, Location drop, RideType rideType);
}
