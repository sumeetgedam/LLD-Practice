import java.util.*;
import java.util.concurrent.*;

import java.time.LocalDateTime;

enum OrderStatus {

	CREATED,
	ACCEPTED,
	PREPARING,
	READY_FOR_PICKUP,
	PICKED_UP,
	DELIVERED,
	CANCELLED

}

enum PartnerStatus  {
	AVAILABLE,
	ADDIGNED,
	OFFLINE
}

class Location {
	double longitude;
	double latitude;

	public Location(double longitude, double latitude) {
		this.longitude = longitude;
		this.latitude = latitude;
	}

	public double getLongitude() {
		return longitude;
	}

	public double getLatitude() {
		return latitude;
	}
}

class User {

	String userId;
	String userName;
	Location location;

	public User(String userId, String userName, Location location) {
		this.userId = userId;
		this.userName = userName;
		this.location = location;
	}

	public String getUserId() {
		return userId;
	}

	public String getUserName() {
		return userName;
	}

	public Location getLocation() {
		return location;
	}
}

class MenuItem {

	String menuItemId;
	String itemName; 
	double price;

	public MenuItem(String menuItemId, String itemName, double price) {
		this.menuItemId = menuItemId;
		this.itemName = itemName;
		this.price = price;
	}

	public String getMenuItemId() {
		return menuItemId;
	}

	public String getItemName() {
		return itemName;
	}

	public double getPrice() {
		return price;
	}

}

class Menu {

	String menuId;

	List<MenuItem> items;

	public Menu(String menuId) {
		this.menuId = menuId;
		this.items = new ArrayList<>();
	}

	public String getMenuId() {
		return menuId;
	}

	public List<MenuItem> getMenuItems() {
		return items;
	}

	public void addItemToMenu(MenuItem item) {
		items.add(item);
	}

}

class Resturant {

	String restuarantId;
	Location location;
	List<Menu> menus;

	public Resturant(String restuarantId, Location location) {
		this.restuarantId = restuarantId;
		this.location = location;
		this.menus = new ArrayList<>();
	}

	public String getRestuarantId() {
		return restuarantId;
	}

	public List<Menu> getMenu() {
		return menus;
	}

	public Location getLocation() {
		return location;
	}

	public void addMenu(Menu menu) {
		menus.add(menu);
	}

}



class DeliveryPartner { 

	private final String deliveryPartnerId;
	private boolean available;

	private Location location;


	public DeliveryPartner(String deliveryPartnerId, boolean status, Location location){
		this.deliveryPartnerId = deliveryPartnerId;
		this.available = status;
		this.location = location;
	}

	public String getDeliveryPartnerId() {
		return deliveryPartnerId;
	}

	public boolean isAvailable() {
		return available;
	}

	public Location getLocation() {
		return location;
	}

	public void setLocation(Location location) {
		this.location = location;
	}

	public void setAvailability(boolean available) {
		this.available = available;
	}
}

class OrderItem {

	String orderItemId;
	String menuItemId;
	int quantity;

	public OrderItem(String orderItemId, String menuItemId, int quantity) {
		this.orderItemId = orderItemId;
		this.menuItemId = menuItemId;
		this.quantity = quantity;
	}

	public String getOrderItemId() {
		return orderItemId;
	}

	public String getMenuItemId() {
		return menuItemId;
	}

	public int getQuantity() {
		return quantity;
	}
}

class Order {

	String orderId;
	String restuarantId;
	String deliveryPartnerId;
	String transactionId;
	String userId;

	OrderStatus orderStatus;

	List<OrderItem> orderItems;

	public Order(String orderId, String restuarantId, String transactionId, String userId) {
		this.orderId = orderId;
		this.restuarantId = restuarantId;
		this.transactionId = transactionId;
		this.deliveryPartnerId = "";
		this.userId = userId;
		this.orderStatus = OrderStatus.CREATED;
		this.orderItems = new ArrayList<>();
	}

	public String getOrderId() {
		return orderId;
	}

	public String getRestuarantId() {
		return restuarantId;
	}

	public String getDeliveryPartnerId() {
		return deliveryPartnerId;
	}

	public String getTransactionId() {
		return transactionId;
	}

	public String getUserId() {
		return userId;
	}

	public List<OrderItem> getOrderItems() {
		return orderItems;
	}

	public void addOrderItem(OrderItem orderItem) {
		orderItems.add(orderItem);
	}

	public void setDeliveryPartner(DeliveryPartner deliveryPartner) {
		if(deliveryPartner == null) {
			return;
		}
		deliveryPartnerId = deliveryPartner.getDeliveryPartnerId();
	}

	public void accept() {
		if(orderStatus != OrderStatus.CREATED) {
			throw new IllegalStateException("Order is not created yet !!!");
		}

		System.out.println("Order " + orderId + " ACCEPTED !!!");

		orderStatus = OrderStatus.ACCEPTED;
	}

	public void startPreparing() {
		if(orderStatus != OrderStatus.ACCEPTED) {
			throw new IllegalStateException("Order is not yet accepted !!!");
		}

		System.out.println("Order " + orderId + " is being prepared !!!");
		orderStatus = OrderStatus.PREPARING;
	}

	public void markReady() {

		if(orderStatus != OrderStatus.PREPARING) {
			throw new IllegalStateException("Order is not yet prepared !!!!");
		}

		System.out.println("Order " + orderId + " is ready to be picked up delivery partner.");
		orderStatus = OrderStatus.READY_FOR_PICKUP;

	}

	public void pickUp() {
		if(orderStatus != OrderStatus.READY_FOR_PICKUP) {
			throw new IllegalStateException("Order is not yet ready to be picked up");
		}

		System.out.println("Order "+ orderId + " is picked up by delivery partner.");

		orderStatus = OrderStatus.PICKED_UP;

	}

	void deliver() {
		if(orderStatus != OrderStatus.PICKED_UP){
			throw new IllegalStateException("Order is not yet picked up");
		}

		System.out.println("Order " + orderId + " is delivered.");

		orderStatus = OrderStatus.DELIVERED;
		System.out.println("Enjoy for Meal !!!");

	}

}

class DeliveryAssignmentService {

	private final String appName;
	private final Map<String, DeliveryPartner> deliveryPartners;

	public DeliveryAssignmentService(String appName) {
		this.appName = appName;
		deliveryPartners = new HashMap<>();
	}
	
	public void addDeliveryPartner(DeliveryPartner dp) {
		deliveryPartners.put(dp.getDeliveryPartnerId(), dp);
	}

	public DeliveryPartner assign(Order order, Resturant r){
		DeliveryPartner tobeAssigned = null;
		int score = Integer.MAX_VALUE;
		for(Map.Entry<String, DeliveryPartner> entry : deliveryPartners.entrySet()) {
			DeliveryPartner dp = entry.getValue();
			if(!dp.isAvailable()) continue;
			Location dpLocation = dp.getLocation();
			Location rLocation = r.getLocation();
			int currentScore = (int)Math.abs(
									Math.abs(dpLocation.getLongitude() - rLocation.getLongitude())
									+ Math.abs(dpLocation.getLatitude() - rLocation.getLongitude())
								);
			if(currentScore < score) {
				tobeAssigned = dp;
				score = currentScore;
			}
		}
		if(tobeAssigned == null) {
			System.out.println("No DeliveryPartner available");
			return null;
		}
		tobeAssigned.setLocation(r.getLocation());
		tobeAssigned.setAvailability(false);
		return tobeAssigned;
	}

	public void completeOrder(Order order, User user) {
		DeliveryPartner dp = deliveryPartners.get(order.getDeliveryPartnerId());
		dp.setLocation(user.getLocation());
	}


}

class OrderApp {

	private String appName;

	private final Map<String, User> users;
	private final Map<String, Resturant> resturants;
	private final DeliveryAssignmentService service;

	public OrderApp(String appName) {
		this.appName = appName;
		this.users = new HashMap<>();
		this.resturants = new HashMap<>();
		this.service = new DeliveryAssignmentService(appName);
	}

	public void addUser(User user) {
		if(users.get(user.getUserId()) != null) {
			System.out.println("User already exists !!!");
			return;
		}
		users.put(user.getUserId(), user);
	} 

	public void addResturant(Resturant resturant) {
		if(resturants.get(resturant.getRestuarantId()) != null) {
			System.out.println("Resturant already exists !!!");
		}
		resturants.put(resturant.getRestuarantId(), resturant);
	}
	
	public void addDeliveryPartner(DeliveryPartner dp) {
		service.addDeliveryPartner(dp);
	}

	public DeliveryPartner findDeliveryPartner(Order order) {
		Resturant r = resturants.get(order.getRestuarantId());
		if(r == null) {
			throw new IllegalArgumentException("Unkown Resturant");
		}
		User u = users.get(order.getUserId());
		if(u == null) {
			throw new IllegalArgumentException("Unkown User");
		}
		return service.assign(order, r);
	}

	public void completeOrder(Order order) {
		User u = users.get(order.getUserId());
		if(u == null) {
			throw new IllegalArgumentException("Unkown User");
		}
		service.completeOrder(order, u);
	}

}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		User u1 = new User("u1", "Sumeet", new Location(50, 60));

		OrderApp app = new OrderApp("Swish");

		app.addUser(u1);

		MenuItem mi1 = new MenuItem("mi1", "ABS", 468);
		MenuItem mi2 = new MenuItem("mi2", "SCD", 234);
		MenuItem mi3 = new MenuItem("mi3", "HTR", 93);
		MenuItem mi4 = new MenuItem("mi4", "DSN", 275);

		Menu m1 = new Menu("m1");
		m1.addItemToMenu(mi1); m1.addItemToMenu(mi2); m1.addItemToMenu(mi3);

		Resturant r1 = new Resturant("r1", new Location(45, 56));


		app.addResturant(r1);

		DeliveryPartner partner1 = new DeliveryPartner("dp1", true, new Location(23, 43));

		DeliveryPartner partner2 = new DeliveryPartner("dp2", true, new Location(45, 56));

		app.addDeliveryPartner(partner1);
		app.addDeliveryPartner(partner2);

		OrderItem oi1 = new OrderItem("oi1", mi1.getMenuItemId(), 2);

		Order o1 = new Order("o1", r1.getRestuarantId(), UUID.randomUUID().toString(), u1.getUserId());
		DeliveryPartner dp1 = app.findDeliveryPartner(o1);
		
		try{
			o1.accept();
			o1.startPreparing();
			o1.markReady();
			o1.setDeliveryPartner(dp1);
			o1.pickUp();
			o1.deliver();
			app.completeOrder(o1);
		}catch(Exception e){
			System.out.println("Action not allowed : " + e.getMessage());
		}
		System.out.println();
		try{
			o1.startPreparing();
		}catch(Exception e){
			System.out.println("Action not allowed : " + e.getMessage());
		}

		





	}
}