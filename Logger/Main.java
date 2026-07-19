import java.time.LocalDateTime;
import java.util.*;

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

	private final Map<LogLevel, List<LogSink>> routingMap = new HashMap<>();

	public void register(LogLevel level, LogSink sink) {
		routingMap.computeIfAbsent(level, k -> new ArrayList<>()).add(sink);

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

	private Logger(LogRouter router) {
		this.router = router;
	}

	public static Logger getInstance(LogRouter router) {
		if(instance == null) {
			synchronized(Logger.class) {
				if(instance ==null) {
					instance = new Logger(router);
				}
			}
		}

		return instance;
	}

	public void log(LogLevel level, String message) {
		LogMessage logMessage = new LogMessage(level, message);

		router.route(logMessage);
	}


}


public class Main {

	public static void main(String[] args) throws InterruptedException {
		
		LogRouter router = new LogRouter();

		router.register(LogLevel.INFO, new ConsoleSink());
		router.register(LogLevel.ERROR, new ConsoleSink());
		router.register(LogLevel.ERROR, new FileSink());

		Logger logger = Logger.getInstance(router);

		logger.log(LogLevel.INFO, "Application Started");

		logger.log(LogLevel.ERROR, "Database Connection failed");

	}
}