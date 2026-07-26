import java.util.*;
import java.util.concurrent.*;

import java.time.LocalDateTime;

enum RideRequestStatus {
	REQUESTED,
	ACCEPTED,
	REJECTED,
	TIMEOUT,
	CANCELLED
}

enum DriverStatus {
	AVAILABLE,
	OFFLINE,
	ON_A_RIDE
}

enum RideStatus {
	DRIVER_ASSIGNED,
	STARTED,
	COMPLETED,
	CANCELLED
}

class Location {

	private final double longitude;
	private final double latitude;

	public Location(double longitude, double latitude) {
		this.longitude = longitude;
		this.latitude = latitude;
	}

	public double distance(Location other) {
		double x = Math.abs(longitude - other.longitude);
		double y = Math.abs(latitude - other.latitude);

		return Math.sqrt(x * x + y * y);
	}

	public double getLongitude() {
		return longitude;
	}

	public double getLatitude() {
		return latitude;
	}
}

class Driver {

	private final String driverId;
	private final String driverName;

	private Location location;

	private DriverStatus status;

	public Driver(String driverId, String driverName, Location location) {
		this.driverId = driverId;
		this.driverName = driverName;
		this.location = location;
		this.status = DriverStatus.AVAILABLE;
	}

	public String getDriverId() {
		return driverId;
	} 

	public String getDriverName() {
		return driverName;
	}

	public Location getLocation() {
		return location;
	}

	public DriverStatus getStatus() {
		return status;
	}

	public boolean isAvailable() {
		return status == DriverStatus.AVAILABLE;
	}

	public void assignRide() {
		status = DriverStatus.ON_A_RIDE;
	}

	public void completeRide() {
		status = DriverStatus.AVAILABLE;
	}

	public void updateLocation(Location location){
		this.location = location;
	}
}

class RideRequest {

	private final String requestId;

	private final String riderId;

	private final Location source;
	private final Location destination;

	private RideRequestStatus status;

	public RideRequest(String requestId, String riderId, Location source, Location destination) {
		this.requestId = requestId;
		this.riderId = riderId;
		this.source = source;
		this.destination = destination;

		this.status = RideRequestStatus.REQUESTED;
	}

	public String getRequestId() {
		return requestId;
	}

	public String getRiderId() {
		return riderId;
	}

	public Location getSource() {
		return source;
	}

	public Location getDestination() {
		return destination;
	}

	public void accept() {
		status = RideRequestStatus.ACCEPTED;
	}

	public void cancel() {
		System.out.println("Ride request : " + requestId + " has been cancelled.");
		status = RideRequestStatus.CANCELLED;
	}
}



class Rider {

	private final String riderId;
	private final String riderName;

	private Location location;

	public Rider(String riderId, String riderName, Location location) {
		this.riderId = riderId;
		this.riderName = riderName;
		this.location = location;
	}

	public String getRiderId() {
		return riderId;
	}

	public Location getRiderLocation() {
		return location;
	}
	
}



class Ride {

	private final String rideId;

	private final String riderId;
	private final String driverId;

	private final Location source;
	private final Location destination;

	private final double fare;

	private RideStatus status;

	public Ride(String rideId, String riderId, String driverId, Location source, Location destination, double fare) {
		this.rideId = rideId;
		this.riderId = riderId;
		this.driverId = driverId;

		this.source = source;
		this.destination = destination;

		this.fare = fare;

		this.status = RideStatus.DRIVER_ASSIGNED;
	}

	public String getRideId() {
		return rideId;
	}

	public String getRiderId() {
		return riderId;
	}

	public String getDriverId() {
		return driverId;
	}

	public Location getSource() {
		return source;
	}

	public Location getDestination() {
		return destination;
	}

	public double getFare() {
		return fare;
	}

	public void startRide() {
		if(status != RideStatus.DRIVER_ASSIGNED){
			throw new IllegalStateException("no Driver has Accepted the Ride yet");
		}
		status = RideStatus.STARTED;
		System.out.println("Ride Started, Enjoy your ride !!");
	}

	public void endRide() {
		if(status != RideStatus.STARTED){
			throw new IllegalStateException("Ride has not started yet !!!");
		}

		status = RideStatus.COMPLETED;
		System.out.println("Ride completed !!");
	}

	public void cancelRide() {
		if(status == RideStatus.COMPLETED){
			throw new IllegalStateException("Ride is already completed , cannot be cancelled now");
		}

		status = RideStatus.CANCELLED;
	}
}

interface FareStrategy {
	double calculateFare(Location source, Location destination);
}

class StandardFareStrategy implements FareStrategy {

	@Override
	public double calculateFare(Location source, Location destination) {
		return 5 * (source.distance(destination));
	}
}

// class SurgeFareStrategy implements FareStrategy {

// 	@Override
// 	public double generateFare(Ride ride){

// 	}
// }

class RideMatchingService {


	public List<Driver> findEligibleDrivers(Collection<Driver> drivers, RideRequest request) {
		List<Driver> eligibleDrivers =  new ArrayList<>();

		for(Driver driver : drivers) {
			if(driver.isAvailable() 
					&& driver.getLocation()
							.distance(request.getSource()) <= 30
						){
				eligibleDrivers.add(driver);
			}

			
		}
		return eligibleDrivers;
	}

	public Driver notifyDrivers(List<Driver> drivers){

		if(drivers.isEmpty()) return null;
		
		return drivers.get(0); // first accepting driver
		
	}


}

class RideManager {

	private Map<String, Rider> riders;
	private Map<String, Driver> drivers;

	private final RideMatchingService matchingService;

	private final FareStrategy fareStrategy;

	public RideManager(Map<String, Driver> drivers, Map<String, Rider> riders, FareStrategy fareStrategy) {
		this.drivers = drivers;
		this.riders = riders;

		this.fareStrategy = fareStrategy;

		this.matchingService = new RideMatchingService();
	}

	public Ride requestRide(RideRequest rideRequest) {

		List<Driver> eligibleDrivers = matchingService.findEligibleDrivers(drivers.values(), rideRequest);

		Driver driver = matchingService.notifyDrivers(eligibleDrivers);

		if(driver == null) {
			System.out.println("No Driver available");
			return null;
		}

		rideRequest.accept();

		driver.assignRide();

		double fare =  fareStrategy.calculateFare(rideRequest.getSource(), rideRequest.getDestination());

		System.out.println("Ride request : " + rideRequest.getRequestId() + " has been Accepted by Driver : " + driver.getDriverName());

		return new Ride(
						UUID.randomUUID().toString(),
						rideRequest.getRiderId(),
						driver.getDriverId(),
						rideRequest.getSource(),
						rideRequest.getDestination(),
						fare
				);
	}

	public void startRide(Ride ride) {
		ride.startRide();
	}

	public void completeRide(Ride ride) {
		ride.endRide();

		Driver driver = drivers.get(ride.getDriverId());
		Rider rider = riders.get(ride.getRiderId());

		driver.updateLocation(ride.getDestination());

		driver.completeRide();

	
		System.out.printf("Ride completed, Total Fare : %.2f%n", ride.getFare());
		System.out.println();
	}

	public void cancelRide(Ride ride) {
		Driver driver = drivers.get(ride.getDriverId());

		ride.cancelRide();
		System.out.println("Ride : " + ride.getRideId() + " Cancelled.");

		if(driver != null) {
			driver.completeRide();
			System.out.println("Driver : " + driver.getDriverId() + " is now " + driver.getStatus());
		}
	}


}

class RideSharingApp {

	
	private final Map<String, Driver> drivers = new HashMap<>();
	private final Map<String, Rider> riders = new HashMap<>();

	private final RideManager rideManager = new RideManager(drivers, riders, new StandardFareStrategy());

	public void addRider(Rider rider) {
		riders.put(rider.getRiderId(), rider);
	}

	public void addDriver(Driver driver){
		drivers.put(driver.getDriverId(), driver);
	}

	public Ride requestRide(RideRequest rq) {
		
		return rideManager.requestRide(rq);
	
	}

	public void startRide(Ride ride) {
		rideManager.startRide(ride);
	}

	public void completeRide(Ride ride) {
		rideManager.completeRide(ride);
	}

	public void cancelRide(Ride ride) {
		rideManager.cancelRide(ride);
	}

}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		RideSharingApp app = new RideSharingApp();

		Rider r1 = new Rider("r1", "Sumeet", new Location(10, 10));
		app.addRider(r1);

		Driver d1 = new Driver("d1", "DAKNL", new Location(3, 2));
		Driver d2 = new Driver("d2", "AODCJ", new Location(14, 14));
		app.addDriver(d1); app.addDriver(d2);

		RideRequest request = new RideRequest("REQ1", "r1", new Location(15, 15), new Location(25, 25));

		Ride ride1 = app.requestRide(request); 

		try{
			app.startRide(ride1);
			
		}catch(Exception e) {
			System.out.println("Action not allowed: " + e.getMessage());
		}

		System.out.println();
		RideRequest request_2 = new RideRequest("REQ2", "r1", new Location(15, 10), new Location(25, 25));

		Ride ride2 = app.requestRide(request_2);
		try{
			app.completeRide(ride2);
			app.completeRide(ride1);
		}catch (Exception e) {
			System.out.println("Action not allowed : " + e.getMessage());
		}
		System.out.println();
		app.cancelRide(ride2);

		RideRequest request_3 = new RideRequest("REQ3", "r1", new Location(10, 10), new Location(25, 25));
		System.out.println();
		request_3.cancel();


		

	}
}