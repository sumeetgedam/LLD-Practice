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
	ASSIGNED,
	OFFLINE
}

class Location {
	private final double longitude;
	private final double latitude;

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

	public double distance(Location other) {
		double x = latitude - other.latitude;
		double y = longitude - other.longitude;

		return Math.sqrt(x * x + y * y);
	}
}

class User {

	private final String userId;
	private final String userName;
	private final Location location;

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

	private final String menuItemId;
	private final String itemName; 
	private final double price;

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

	private final String restuarantId;
	private final Location location;
	
	private final List<MenuItem> menu = new ArrayList<>();

	public Resturant(String restuarantId, Location location) {
		this.restuarantId = restuarantId;
		this.location = location;
	}

	public String getRestuarantId() {
		return restuarantId;
	}

	
	public Location getLocation() {
		return location;
	}

	public void addMenuItem(MenuItem menuItem) {
		menu.add(menuItem);
	}

}



class DeliveryPartner { 

	private final String partnerId;
	private PartnerStatus status;

	private Location currentLocation;


	public DeliveryPartner(String deliveryPartnerId, Location location){
		this.partnerId = deliveryPartnerId;
		this.status = PartnerStatus.AVAILABLE;
		this.currentLocation = location;
	}

	public String getPartnerId() {
		return partnerId;
	}

	public boolean isAvailable() {
		return status == PartnerStatus.AVAILABLE;
	}

	public Location getLocation() {
		return currentLocation;
	}

	public void setLocation(Location location) {
		this.currentLocation = location;
	}

	public void assign() {
		status = PartnerStatus.ASSIGNED;
	}

	public void free() {
		status = PartnerStatus.AVAILABLE;
	}

}

class OrderItem {

	// private final String orderItemId;
	private final String menuItemId;
	private final int quantity;

	public OrderItem(String menuItemId, int quantity) {
		this.menuItemId = menuItemId;
		this.quantity = quantity;
	}

	// public String getOrderItemId() {
	// 	return orderItemId;
	// }

	public String getMenuItemId() {
		return menuItemId;
	}

	public int getQuantity() {
		return quantity;
	}
}

class Order {

	private final String orderId;

	private final String restuarantId;
	private final String userId;

	private String partnerId;

	private OrderStatus orderStatus;

	private final List<OrderItem> orderItems = new ArrayList<>();

	public Order(String orderId, String restuarantId, String userId) {
		this.orderId = orderId;
		this.restuarantId = restuarantId;
		this.userId = userId;
		this.orderStatus = OrderStatus.CREATED;
	}

	public String getOrderId() {
		return orderId;
	}

	public String getRestuarantId() {
		return restuarantId;
	}

	public String getPartnerId() {
		return partnerId;
	}

	public String getUserId() {
		return userId;
	}

	public void addOrderItem(OrderItem orderItem) {
		orderItems.add(orderItem);
	}

	public void assignPartner(String partnerId) {
		this.partnerId = partnerId;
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

	
	private final Map<String, DeliveryPartner> deliveryPartners;

	public DeliveryAssignmentService(Map<String, DeliveryPartner> partners) {
		this.deliveryPartners = partners;
	}
	

	public DeliveryPartner assign(Order order, Resturant r){
		DeliveryPartner tobeAssigned = null;
		double minDistance = Double.MAX_VALUE;
		for(DeliveryPartner dp : deliveryPartners.values()) {
			if(!dp.isAvailable()) continue;

			double distance = dp.getLocation().distance(r.getLocation());
			
			if(distance < minDistance) {
				tobeAssigned = dp;
				minDistance = distance;
			}
		}
		if(tobeAssigned != null) {
			tobeAssigned.assign();
			order.assignPartner(tobeAssigned.getPartnerId());
		}

		return tobeAssigned;
	}

	


}

class OrderApp {

	

	private final Map<String, User> users = new HashMap<>();
	private final Map<String, Resturant> resturants = new HashMap<>();
	private final Map<String, DeliveryPartner> partners = new HashMap<>();
	private final DeliveryAssignmentService service = new DeliveryAssignmentService(partners);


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
	
	public void addDeliveryPartner(DeliveryPartner partner) {
		partners.put(partner.getPartnerId(), partner);
	}

	public void findDeliveryPartner(Order order) {
		Resturant r = resturants.get(order.getRestuarantId());
		if(r == null) {
			throw new IllegalArgumentException("Unkown Resturant");
		}
		
		service.assign(order, r);
	}

	public void completeOrder(Order order) {
		DeliveryPartner partner = partners.get(order.getPartnerId());

		User u = users.get(order.getUserId());

		order.deliver();
		
		partner.setLocation(u.getLocation());
		partner.free();
	}

}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		OrderApp app = new OrderApp();

		User u1 = new User("u1", "Sumeet", new Location(50, 60));

		DeliveryPartner partner1 = new DeliveryPartner("dp1", new Location(23, 43));
		DeliveryPartner partner2 = new DeliveryPartner("dp2", new Location(45, 56));

		Resturant r1 = new Resturant("r1", new Location(45, 56));

		app.addDeliveryPartner(partner1);
		app.addDeliveryPartner(partner2);

		app.addUser(u1);

		app.addResturant(r1);
		

		Order o1 = new Order("o1", "r1", "u1");
		
		o1.addOrderItem(new OrderItem("m1", 2));

		
		
		try{
			o1.accept();
			o1.startPreparing();
			o1.markReady();
			app.findDeliveryPartner(o1);
			o1.pickUp();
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