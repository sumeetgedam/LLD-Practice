import java.util.*;
import java.util.concurrent.*;

import java.time.LocalDateTime;

enum ChannelType {
	EMAIL,
	SMS,
	PUSH
}

enum TemplateType {
	OTP,
	MARKETING,
	TRANSACTION
}

class User {

	private final String userId;
	private final String emailId;
	private final String phoneNumber;

	private ChannelType preferredChannel;

	public User(String userId, String emailId, 
			String phoneNumber, ChannelType preferredChannel) {
		this.userId = userId;
		this.emailId = emailId;
		this.phoneNumber = phoneNumber;
		this.preferredChannel = preferredChannel;
	}

	public String getUserId() {
		return userId;
	}

	public String getEmailId() {
		return emailId;
	}

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public ChannelType getPreferredChannel() {
		return preferredChannel;
	}
}

class Notification {

	private final String notificationId;
	private final String message;
	private final TemplateType template;
	private final LocalDateTime timeStamp;

	public Notification(String notificationId, String message,
					TemplateType template) {
		this.notificationId = notificationId;
		this.message = message;
		this.template = template;
		this.timeStamp = LocalDateTime.now();
	}

	public String getMesssage() {
		return message;
	}


	public TemplateType getTemplateType() { 
		return template;
	}

	public LocalDateTime getTimeStamp() {
		return timeStamp;
	}
 
}

class NotificationTask {

	User user;
	Notification notification;
	ChannelType channelType;

	public NotificationTask(User user, Notification notification, ChannelType channelType) {
		this.user = user;
		this.notification = notification;
		this.channelType = channelType;
	}

	public User getUser() {
		return user;
	}

	public Notification getNotification() {
		return notification;
	}

	public ChannelType getChannelType() {
		return channelType;
	}
}

interface NotificationChannel {

	void send(User user, Notification notification);

}

class EmailNotification implements NotificationChannel {

	@Override
	public void send(User user,Notification notification) {
		System.out.println("Email notification sent to : " + user.getEmailId()
			+ " | Message : " + notification.getMesssage());
	}
}

class SMSNotification implements NotificationChannel {

	@Override
	public void send(User user,Notification notification) {
		System.out.println("SMS notification sent to : " + user.getEmailId()
			+ " | Message : " + notification.getMesssage());
	}

}

class PushNotification implements NotificationChannel {

	@Override
	public void send(User user,Notification notification) {
		System.out.println("Push notification sent to : " + user.getEmailId()
			+ " | Message : " + notification.getMesssage());
	}	

}

interface NotificationTemplate {
	String generateMessage(String data);
}

class OTPTemplate implements NotificationTemplate {

	@Override
	public String generateMessage(String data) {
		return "Your OTP is : " + data;
	}
}

class MarketingTemplate implements NotificationTemplate {

	@Override
	public String generateMessage(String data) {
		return "Marketing Offer : " + data;
	}

}

class TransactionTemplate implements NotificationTemplate {

	@Override
	public String generateMessage(String data) {
		return "Transaction Alert : " + data;
	}

}


class NotificationService {

	private final Map<ChannelType, NotificationChannel> channelMap;
	private final Map<TemplateType, NotificationTemplate> templateMap;

	private final BlockingQueue<NotificationTask> notificationQueue;
	private final Thread workerThread;

	private volatile boolean running = true;

	public NotificationService(int queueCapacity)  {
		this.channelMap = new HashMap<>();
		this.templateMap = new HashMap<>();

		this.notificationQueue = new ArrayBlockingQueue<>(queueCapacity);

		registerDefaultChannels();
		registerDefaultTemplates();

		this.workerThread = new Thread(this::processNotification);
		this.workerThread.start();
	}

	private void registerDefaultChannels() {
		channelMap.put(ChannelType.EMAIL, new EmailNotification());
		channelMap.put(ChannelType.SMS, new SMSNotification());
		channelMap.put(ChannelType.PUSH, new PushNotification());
	}

	public void registerDefaultTemplates() {
		templateMap.put(TemplateType.OTP, new OTPTemplate());
		templateMap.put(TemplateType.MARKETING, new MarketingTemplate());
		templateMap.put(TemplateType.TRANSACTION, new TransactionTemplate());
	}

	public void send(User user, TemplateType templateType, String data) {
		NotificationTemplate template = templateMap.get(templateType);

		if(template == null) {
			throw new IllegalArgumentException("Unsupported template type : " + templateType);
		}

		String message = template.generateMessage(data);

		Notification notification = new Notification(
									UUID.randomUUID().toString(),
									message,
									templateType
								);
		NotificationTask task = new NotificationTask(
									user, 
									notification,
									user.getPreferredChannel()
								);

		boolean added = notificationQueue.offer(task);
		
		if(!added) {
			handleFullQueue(task);
		}

		
	}

	public void processNotification() {
		while(running || !notificationQueue.isEmpty()) {
			try {
				NotificationTask task = notificationQueue.poll(1, TimeUnit.SECONDS);

				if(task == null) continue;
				
				NotificationChannel channel = channelMap.get(task.getChannelType());

				if(channel == null) {
					System.out.println("Unsupported channel : " + task.getChannelType());
					return;
				}

				channel.send(task.getUser(), task.getNotification());
				

			}catch(InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}
	}

	private void handleFullQueue(NotificationTask task) {
		if(task.getNotification().getTemplateType() == TemplateType.MARKETING) {
			System.out.println("Dropping Marketing Notification : " + task.getNotification().getMesssage());
			return;
		}

		try {
			notificationQueue.put(task);
		}catch(InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}


	public void shutdown() {
		running = false;
		workerThread.interrupt();
	}
}


public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		User u1 = new User("u1", "u1@gmail.com", "208393847", ChannelType.EMAIL);

		User u2 = new User("u2", "u2@gmail.com", "827399823", ChannelType.SMS);

		User u3 = new User("u3", "u3@gmail.com", "293712213", ChannelType.PUSH);

		NotificationService notificationService = new NotificationService(5);

		notificationService.send(u1, TemplateType.OTP, "192738");
		notificationService.send(u2, TemplateType.MARKETING, "50% off on premium plan");
		notificationService.send(u3, TemplateType.TRANSACTION, "$40 deducted from your account");

		Thread.sleep(1000);

		notificationService.shutdown();

	}
}