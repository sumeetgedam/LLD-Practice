import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

class RequestContext {
	
	private final String identifier;
	private final long timeStampMillis;

	public RequestContext(String identifier, long timeStampMillis) {
		this.identifier = identifier;
		this.timeStampMillis = timeStampMillis;
	}

	public String getIdentifier() {
		return identifier;
	} 

	public long getTimeStampMillis() {
		return timeStampMillis;
	}
}

class Plan {

	private final int bucketSize;
	private final int refillRatePerSecond;

	public Plan(int bucketSize, int refillRatePerSecond) {
		this.bucketSize = bucketSize;
		this.refillRatePerSecond = refillRatePerSecond;
	}

	public int getBucketSize() {
		return bucketSize;
	}

	public int getRefillRatePerSecond() {
		return refillRatePerSecond;
	}

}

class TokenBucket {

	private int currentTokens;
	private long lastRefillTimeMillis;

	public TokenBucket(int bucketSize, long currentTimeMillis) {
		this.currentTokens = bucketSize;
		this.lastRefillTimeMillis = currentTimeMillis;
	}

	public synchronized boolean tryConsume(long currentTimeMillis, Plan plan) {
		refill(currentTimeMillis, plan);


		if(currentTokens > 0) {
			currentTokens--;
			return true;
		}
		return false;
	}

	public void refill(long currentTimeMillis, Plan plan){
		long elapsedMillies = currentTimeMillis - lastRefillTimeMillis;

		if(elapsedMillies <= 0) {
			return;
		}

		int tokensToAdd = (int)((elapsedMillies / 1000.0) * plan.getRefillRatePerSecond());

		if(tokensToAdd > 0) {
			currentTokens = Math.min(plan.getBucketSize(), currentTokens + tokensToAdd);

			lastRefillTimeMillis = currentTimeMillis;
		}
	}

}


interface RateLimitingStrategy {
	boolean allow(RequestContext request);
}

class TokenBucketStrategy implements RateLimitingStrategy {
	
	private final Map<String, TokenBucket> buckets = new ConcurrentHashMap<>();
	private final Plan plan;

	public TokenBucketStrategy(Plan plan) {
		this.plan = plan;
	}

	@Override
	public boolean allow(RequestContext request) {
		TokenBucket bucket = buckets
								.computeIfAbsent(
									request.getIdentifier(), 
									id -> new TokenBucket(
										plan.getBucketSize(), 
										request.getTimeStampMillis()
									)
								);

		return bucket.tryConsume(request.getTimeStampMillis(), plan);
	}

}

class RateLimiter {

	private final RateLimitingStrategy strategy;

	public RateLimiter(RateLimitingStrategy strategy) {
		this.strategy = strategy;
	}

	public boolean allow(RequestContext request) {
		return strategy.allow(request);
	}
}

public class Main {

	public static void main(String[] args) throws InterruptedException {
		Plan freePlan  = new Plan(5, 1); // bucketSize = 5, refillRate = 1 token / sec;

		RateLimiter rateLimiter = new RateLimiter(new TokenBucketStrategy(freePlan));

		String userId = "user-1";

		for(int i = 1; i <= 7; i++) {
			RequestContext request  = new RequestContext(userId, System.currentTimeMillis());

			System.out.println("Request " + i + " allowed : " + rateLimiter.allow(request));
		}

		Thread.sleep(2000);

		RequestContext request = new RequestContext(userId, System.currentTimeMillis());

		System.out.println("After refill allowed : " + rateLimiter.allow(request));

	}
}