package managers;

import entities.Trip;
import enums.PaymentMethodType;
import repositories.TripRepository;
import services.NotificationService;
import services.PaymentService;

/**
 * Manager because it owns trip lifecycle transitions and resource release.
 * It keeps start/end rules close to trip state and coordinates driver release after successful trip completion.
 * Payment is called before releasing the driver in this demo; if payment fails, trip remains STARTED for manual recovery.
 */
public class TripLifeCycleManager {
	private final TripRepository tripRepository;
	private final DriverAvailabilityManager availabilityManager;
	private final PaymentService paymentService;
	private final NotificationService notificationService;
	
	public TripLifeCycleManager(TripRepository tripRepository, DriverAvailabilityManager availabilityManager,
			PaymentService paymentService, NotificationService notificationService) {
		this.tripRepository = tripRepository;
		this.availabilityManager = availabilityManager;
		this.paymentService = paymentService;
		this.notificationService = notificationService;
	}
	
	public void startTrip(String tripId, String driverId) {
		Trip trip = getTripOrThrow(tripId);
		if(trip.getDriverId().equals(driverId)==false) {
			throw new IllegalArgumentException("Only assigned driver can end the trip");
		}
		trip.start();
		notificationService.notifyAsync(trip.getRiderId(), "Trip " + tripId + " has started.");
	}
	
	public void endTrip(String tripId, String driverId, PaymentMethodType paymentMethodType) {
		Trip trip = getTripOrThrow(tripId);
		if(trip.getDriverId().equals(driverId)==false) {
			throw new IllegalArgumentException("Only assigned driver can end the trip.");
		}
		boolean paid = paymentService.collectPayment(trip.getRiderId(), trip.getFare(), paymentMethodType);
		if(paid==false) {
			throw new IllegalStateException("Payment Failed. Trip not ended so support can retry or recover");
		}
		trip.end();
		availabilityManager.releaseDriver(driverId);
		notificationService.notifyAsync(trip.getRiderId(), "Trip " + tripId + " has ended. Fare: " + trip.getFare());
	}
	
	private Trip getTripOrThrow(String tripId) {
		return tripRepository.findById(tripId).orElseThrow(() -> new IllegalArgumentException("Unknown trip: "+tripId));
	}
}
