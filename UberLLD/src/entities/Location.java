package entities;

/**
 * Location is immutable because coordinates are value objects.
 * If a driver moves, we replace the Location in DriverAvailabilityManager instead of mutating this object.
 * This removes shared-reference bugs when multiple threads read pickup/drop/driver coordinates.
 */
public class Location {
	
	private final double latitude;
	private final double longitude;
	
	public Location(double latitude, double longitude) {
		this.latitude = latitude;
		this.longitude = longitude;
	}
	
	
	
	public double getLatitude() {
		return latitude;
	}



	public double getLongitude() {
		return longitude;
	}


	public double distanceTo(Location other) {
	    double earthRadius = 6371;
	    double latDiff = Math.toRadians(this.latitude - other.getLatitude());
	    double lonDiff = Math.toRadians(this.longitude - other.getLongitude());
	    double lat1InRadians = Math.toRadians(this.latitude);
	    double lat2InRadians = Math.toRadians(other.getLatitude());

	    // 'a' is the Haversine intermediate value — do NOT sqrt it here
	    double a = Math.pow(Math.sin(latDiff / 2), 2)
	             + Math.cos(lat1InRadians)
	             * Math.cos(lat2InRadians)
	             * Math.pow(Math.sin(lonDiff / 2), 2);

	    double curvature = 2 * Math.asin(Math.sqrt(a)); // sqrt(a) is always ≤ 1.0 — safe
	    return earthRadius * curvature;
	}
	
	@Override
    public String toString() {
        return "(" + latitude + ", " + longitude + ")";
    }
}
