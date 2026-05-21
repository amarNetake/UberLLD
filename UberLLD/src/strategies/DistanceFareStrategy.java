package strategies;

import entities.Location;
import enums.RideType;

/**
 * Simple stateless fare strategy.
 * Base and multiplier are hard-coded for interview time shortage; in production they would come from config/rules service.
 */
public class DistanceFareStrategy implements FareStrategy{

	@Override
	public double calculateFare(Location pickup, Location drop, RideType rideType) {
		double baseFair = 50.0;
		double distance = pickup.distanceTo(drop);
		double multiplier;
		switch(rideType) {
			case RideType.SUV:
				multiplier = 30.0;
				break;
			case RideType.SEDAN:
				multiplier = 20.0;
				break;
			case RideType.AUTO:
				multiplier = 12.0;
				break;
			default:
				multiplier = 20.0;
				
		}
		return baseFair + distance * multiplier;
		
	}
	
}
