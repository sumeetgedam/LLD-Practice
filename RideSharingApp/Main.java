import java.util.*;
import java.util.concurrent.*;

import java.time.LocalDateTime;

enum RideRequestStatus {
	REQUESTED,
	ACCEPTED,
	REJECTED,
	INVALID,
	TIMEOUT
}

enum DriverStatus {
	AVAILABLE,
	OFFLINE,
	ON_A_RIDE
}

enum RideStatus {
	REQUESTED,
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

	public Location getDriverLocation() {
		return location;
	}

	public DriverStatus getDriverStatus() {
		return status;
	}

	public void goOffline() {
		status = DriverStatus.OFFLINE;
	}

	public boolean incomingRequest(RideRequest rideRequest, double fare) {
		double x = rideRequest.getRideSource().distance(location);
		double y = rideRequest.getRideSource().distance(rideRequest.getRideDestination());

		return x + y < 50 && fare > (x+y);
	}

	public void setDriverLocation(Location location){
		location = location;
	}
}

class RideRequest {

	private final String rideRequestId;
	private final String riderId;
	private final Location source;
	private final Location destination;
	private final RideRequestStatus status;

	public RideRequest(String rideRequestId, String riderId, Location source, Location destination) {
		this.rideRequestId = rideRequestId;
		this.riderId = riderId;
		this.source = source;
		this.destination = destination;
		this.status = RideRequestStatus.REQUESTED;
	}

	public String getRideRequestId() {
		return rideRequestId;
	}

	public String getRiderId() {
		return riderId;
	}

	public Location getRideSource() {
		return source;
	}

	public Location getRideDestination() {
		return destination;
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

class RideRequestMatching {


	public Map<String, Driver> findEligibleDrivers(Map<String, Driver> drivers, RideRequest rideRequest) {
		Map<String, Driver> eligibleDrivers=  new HashMap<>();

		for(Driver driver : drivers.values()) {
			if(driver.getDriverStatus() == DriverStatus.OFFLINE) continue;

			double currScore = driver.getDriverLocation().distance(rideRequest.getRideSource());
			// System.out.println(currScore);
			if(currScore < 30.0) {
				eligibleDrivers.put(driver.getDriverId(), driver);
			}
		}
		return eligibleDrivers;
	}

	public Driver notifyDrivers(Map<String, Driver> drivers, RideRequest rideRequest, double fare){

		for(Driver driver : drivers.values()) {

			if(driver.incomingRequest(rideRequest, fare)){
				return driver;
			}
		}
		return null;
		
	}

	public Ride createRide(Driver driver, RideRequest rideRequest) {

		return new Ride(UUID.randomUUID().toString(), 
				rideRequest.getRiderId(), 
				driver.getDriverId(), 
				rideRequest.getRideSource(),
				rideRequest.getRideDestination()
			);
	}

}

class Ride {

	private final String rideId;
	private final String riderId;
	private final String driverId;
	private final Location source;
	private final Location destination;
	private RideStatus status;

	public Ride(String rideId, String riderId, String driverId, Location source, Location destination) {
		this.rideId = rideId;
		this.riderId = riderId;
		this.driverId = driverId;
		this.source = source;
		this.destination = destination;
		this.status = RideStatus.REQUESTED;
	}

	public String getRideId() {
		return rideId;
	}

	public String getRideRiderId() {
		return riderId;
	}

	public String getRideDriverId() {
		return driverId;
	}

	public Location getRideSource() {
		return source;
	}

	public Location getRideDestination() {
		return destination;
	}

	public void setRideStatus(RideStatus status) {
		this.status = status;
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
}

interface FareStrategy {
	double generateFare(RideRequest rideRequest);
}

class StandardFareStrategy implements FareStrategy {

	@Override
	public double generateFare(RideRequest rideRequest) {
		Location source = rideRequest.getRideSource();
		Location destination = rideRequest.getRideDestination();
		return 5 * (source.distance(destination));
	}
}

// class SurgeFareStrategy implements FareStrategy {

// 	@Override
// 	public double generateFare(Ride ride){

// 	}
// }


class RideAssignmentService {

	private final Map<String, Driver> drivers;
	private final RideRequestMatching rideMatch = new RideRequestMatching();
	private final FareStrategy fareStrategy;

	public RideAssignmentService(Map<String, Driver> drivers) {
		this.drivers = drivers;
		this.fareStrategy = new StandardFareStrategy();
	}

	public Ride assignRide(RideRequest rideRequest) {
		Map<String, Driver> eligibleDrivers = rideMatch.findEligibleDrivers(drivers, rideRequest);
		double fare = fareStrategy.generateFare(rideRequest);
		Driver acceptedDriver = rideMatch.notifyDrivers(eligibleDrivers, rideRequest, fare);
		if(acceptedDriver == null) {
			System.out.println("No Driver has Accepted your request please try increasing the fare manually");
		}
		Ride createdRide = rideMatch.createRide(acceptedDriver, rideRequest);

		createdRide.setRideStatus(RideStatus.DRIVER_ASSIGNED);
		return createdRide;

	}
}


class RideSharingApp {

	private Map<String, Rider> riders = new HashMap<>();
	private Map<String, Driver> drivers = new HashMap<>();

	private RideAssignmentService service  = new RideAssignmentService(drivers);
	

	public void addRider(Rider rider) {
		riders.put(rider.getRiderId(), rider);
	}

	public void addDriver(Driver driver){
		drivers.put(driver.getDriverId(), driver);
	}

	public Ride requestRide(Rider rider, Location destination) {
		RideRequest rq = new RideRequest(
							UUID.randomUUID().toString(),
							rider.getRiderId(), 
							rider.getRiderLocation(), 
							destination
						);
		return service.assignRide(rq);
	
	}

	public void startRide(Ride ride) {
		Driver driver = drivers.get(ride.getRideDriverId());
		if(driver == null) {
			System.out.println("Invalid driver Id !!!");
			return;
		}
		driver.setDriverLocation(ride.getRideSource());
		ride.startRide();
	}

	public void endRide(Ride ride) {
		Driver driver = drivers.get(ride.getRideDriverId());
		driver.setDriverLocation(ride.getRideDestination());
		ride.endRide();
	}

}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		RideSharingApp app = new RideSharingApp();

		Rider r1 = new Rider("r1", "AJSBKDC", new Location(24, 54));
		app.addRider(r1);

		Driver d1 = new Driver("d1", "DAKNL", new Location(98, 34));
		Driver d2 = new Driver("d2", "AODCJ", new Location(28, 44));
		app.addDriver(d1); app.addDriver(d2);

		Ride ride1 = app.requestRide(r1, new Location(34, 64)); 

		try{
			app.startRide(ride1);
			app.endRide(ride1);
		}catch(Exception e) {
			System.out.println("Action not allowed: " + e.getMessage());
		}

		Ride ride2 = app.requestRide(r1 , new Location(56, 76));
		try{
			app.endRide(ride2);
		}catch (Exception e) {
			System.out.println("Action not allowed : " + e.getMessage());
		}
		

	}
}