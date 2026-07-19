import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;

enum LogLevel {
	DEBUG,
	INFO,
	WARN,
	ERROR
}

class LogMessage {

	private final LogLevel level;
	private final String message;
	private final LocalDateTime timeStamp;

	public LogMessage(LogLevel level, String message) {
		this.level = level;
		this.message = message;
		this.timeStamp = LocalDateTime.now();
	}

	public LogLevel getLevel() {
		return level;
	}

	public String getMessage() {
		return message;
	}

	public LocalDateTime getTimeStamp() {
		return timeStamp;
	}

	@Override
	public String toString() {
		return "[ " + timeStamp + " ]" + 
			"[ " + level + " ] : " +
			message;
	}
}

interface LogSink {
	void write(LogMessage message);
}

class ConsoleSink implements LogSink {

	@Override
	public void write(LogMessage message) {
		System.out.println(message);
	}
}

class FileSink implements LogSink {

	@Override
	public void write(LogMessage message) {
		System.out.println("[FILE] " + message);
	}

}

class DatabaseSink implements LogSink {

	@Override
	public void write(LogMessage message) {
		System.out.println("[DB] " + message);
	}
}

class LogRouter {

	private final Map<LogLevel, List<LogSink>> routingMap = new ConcurrentHashMap<>();

	public void register(LogLevel level, LogSink sink) {
		routingMap
			.computeIfAbsent(level, k -> new CopyOnWriteArrayList<>())
			.add(sink);

	}

	public void route(LogMessage message) {
		List<LogSink> sinks = routingMap.getOrDefault(
			message.getLevel(), Collections.emptyList());

		for(LogSink sink : sinks) {
			sink.write(message);
		}
	}
}

class Logger {

	private static volatile Logger instance;

	private final LogRouter router;
	private final BlockingQueue<LogMessage> queue;
	private final Thread workerThread;
	private volatile boolean running = true;

	private Logger(LogRouter router, int queueCapacity) {
		this.router = router;
		this.queue = new ArrayBlockingQueue<>(queueCapacity);

		this.workerThread = new Thread(this::processLogs);
		this.workerThread.setDaemon(true);
		this.workerThread.start();
	}

	public static Logger getInstance(LogRouter router, int queueCapacity) {
		if(instance == null) {
			synchronized(Logger.class) {
				if(instance ==null) {
					instance = new Logger(router, queueCapacity);
				}
			}
		}

		return instance;
	}

	public void log(LogLevel level, String message) {
		LogMessage logMessage = new LogMessage(level, message);

		boolean added = queue.offer(logMessage);

		if(!added){
			handleQueueFull(logMessage);
		}
	}

	private void processLogs() {
		while(running || !queue.isEmpty()) {
			try {
				LogMessage logMessage = queue.poll(1, TimeUnit.SECONDS);

				if(logMessage != null) {
					router.route(logMessage);
				}

			}catch(InterruptedException e) {
				Thread.currentThread().interrupt();
				break;
			}
		}
	}

	private void handleQueueFull(LogMessage logMessage) {
		if(logMessage.getLevel() == LogLevel.ERROR) {
			try {
				queue.put(logMessage);
			}catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		}
	}

	public void shutDown(){
		running = false;
		workerThread.interrupt();
	}
}


public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		LogRouter router = new LogRouter();

		router.register(LogLevel.INFO, new ConsoleSink());
		
		router.register(LogLevel.ERROR, new ConsoleSink());
		router.register(LogLevel.ERROR, new FileSink());
		router.register(LogLevel.ERROR, new DatabaseSink());

		Logger logger = Logger.getInstance(router, 2);

		logger.log(LogLevel.INFO, "Application Started");
		logger.log(LogLevel.INFO, "Application Started");
		logger.log(LogLevel.ERROR, "Database Connection failed");
		
		logger.log(LogLevel.INFO, "Application Started");
		logger.log(LogLevel.DEBUG, "Debugging user flow");
		logger.log(LogLevel.ERROR, "Database Connection failed");

		Thread.sleep(1000);

		logger.shutDown();

	}
}