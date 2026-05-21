package client;

import java.util.EnumSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import entities.Driver;
import entities.Location;
import entities.RideRequest;
import entities.Rider;
import entities.Trip;
import enums.PaymentMethodType;
import enums.RideType;
import managers.DriverAvailabilityManager;
import managers.RideAssignmentManager;
import managers.TripLifeCycleManager;
import notifications.ConsoleNotificationChannel;
import payments.ExternalPaymentProcessorStub;
import repositories.DriverRepository;
import repositories.RideRequestRepository;
import repositories.RiderRepository;
import repositories.TripRepository;
import services.HistoryService;
import services.NotificationService;
import services.PaymentService;
import services.RideService;
import strategies.DistanceFareStrategy;
import strategies.NearestDriverMatchingStrategy;

/**
 * Runnable demo that wires dependencies manually, keeping the project plain Java.
 * Executor choice: newFixedThreadPool(4) gives bounded concurrency for notifications.
 * We avoid newCachedThreadPool because notification bursts could create too many threads in an interview demo.
 * We avoid single-thread executors because notifying multiple nearby drivers should not be unnecessarily serialized.
 */
public class Main {
	public static void main(String[] args) throws InterruptedException {
        ExecutorService notificationExecutor = Executors.newFixedThreadPool(4);
        try {
            RiderRepository riderRepository = new RiderRepository();
            DriverRepository driverRepository = new DriverRepository();
            RideRequestRepository requestRepository = new RideRequestRepository();
            TripRepository tripRepository = new TripRepository();

            NotificationService notificationService = new NotificationService(
                    new ConsoleNotificationChannel(), notificationExecutor);
            PaymentService paymentService = new PaymentService(new ExternalPaymentProcessorStub());

            DriverAvailabilityManager availabilityManager = new DriverAvailabilityManager(driverRepository);
            RideAssignmentManager assignmentManager = new RideAssignmentManager(
                    availabilityManager,
                    new NearestDriverMatchingStrategy(availabilityManager),
                    notificationService,
                    10.0);

            RideService rideService = new RideService(
                    riderRepository,
                    requestRepository,
                    tripRepository,
                    assignmentManager,
                    new DistanceFareStrategy(),
                    notificationService);
            TripLifeCycleManager tripLifecycleManager = new TripLifeCycleManager(
                    tripRepository, availabilityManager, paymentService, notificationService);
            HistoryService historyService = new HistoryService(tripRepository);

            riderRepository.save(new Rider("R1", "Amar", "9999999999"));
            driverRepository.save(new Driver("D1", "Dev", "8888888888", EnumSet.of(RideType.SEDAN, RideType.SUV)));
            driverRepository.save(new Driver("D2", "Shubham", "7777777777", EnumSet.of(RideType.AUTO, RideType.SEDAN)));

            availabilityManager.markOnline("D1", new Location(19.076, 72.877));  // ~1 km from pickup
            availabilityManager.markOnline("D2", new Location(19.080, 72.880));

            RideRequest request = rideService.requestRide("R1",
            	    new Location(19.085, 72.883),   // pickup
            	    new Location(19.120, 72.910),   // drop
            	    RideType.SEDAN);
            Trip trip = rideService.acceptRide(request.getId(), "D1");
            tripLifecycleManager.startTrip(trip.getId(), "D1");
            tripLifecycleManager.endTrip(trip.getId(), "D1", PaymentMethodType.UPI);

            System.out.println("Rider history count: " + historyService.getRiderTrips("R1").size());
            Thread.sleep(300);
        } finally {
            notificationExecutor.shutdown();
        }
    }
}
