
//void addResource(String resourceId, String strategy, String limits)
//boolean isAllowed(String resourceId, int resourceId)

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

enum RateLimiterType{
    TOKEN_BUCKET,
    SLIDING_WINDOW,
    FIXED_WINDOW
}


interface RateLimiter{
    boolean isAllowed();
}

class FixedWindowRateLimiter implements RateLimiter{
    private long windowSize; // milliseconds
    private int maxRequest;
    private int requests;
    private long windowStart; // milliseconds
    public FixedWindowRateLimiter(long windowSize, int maxRequest) {
        this.windowSize = windowSize;
        this.maxRequest = maxRequest;
        this.requests = 0;
        this.windowStart = System.currentTimeMillis();
    }

    @Override
    public boolean isAllowed() {
        long now = System.currentTimeMillis();
        if(now-windowStart>=windowSize){
            windowStart += windowSize;
            requests = 0;
        }
        if(requests<maxRequest){
            requests += 1;
            return true;
        }
        return false;
    }
}

class SlidingWindowRateLimiter implements RateLimiter{
    private long windowSize; // milliseconds
    private int maxRequest;
    private Deque<Long>requests;

    public SlidingWindowRateLimiter(long windowSize, int maxRequest) {
        this.windowSize = windowSize;
        this.maxRequest = maxRequest;
        requests = new ArrayDeque<>();
    }

    @Override
    public boolean isAllowed() {
        long now = System.currentTimeMillis();

        while(!requests.isEmpty() && now-requests.peek()>=windowSize){
            requests.pollFirst();
        }

        if(requests.size()<maxRequest){
            requests.offerLast(now);
            return true;
        }
        return false;
    }
}


class TokenBucketRateLimiter implements RateLimiter{
    private int capacity;
    private int rate;
    private long lastRefillTimeStamp;
    private int tokens;

    public TokenBucketRateLimiter(int capacity, int rate, int lastRefillTimeStamp) {
        this.capacity = capacity;
        this.rate = rate;
        this.lastRefillTimeStamp = lastRefillTimeStamp;
        this.tokens = capacity;
    }

    @Override
    public boolean isAllowed() {
        long now = System.currentTimeMillis();
        tokens = Math.min((int)(now-lastRefillTimeStamp)*rate,capacity);
        if(tokens>0){
            tokens -= 1;
            return true;
        }
        return false;
    }
}


class RateLimiterFactory{
    public RateLimiter getRateLimiter(RateLimiterType type,long windowSize,int maxrequest){
        if(type==RateLimiterType.SLIDING_WINDOW) return new SlidingWindowRateLimiter(windowSize,maxrequest);
        else if(type == RateLimiterType.FIXED_WINDOW) return new FixedWindowRateLimiter(windowSize,maxrequest);
        return null;
    }
}

class RateLimitingService{
    private Map<String,RateLimiter>rateLimiterMap;

    public RateLimitingService() {
        this.rateLimiterMap = new HashMap<>();
    }

    public void addResource(String resourceId, RateLimiterType rateLimiterType, String limits){
        long windowSize = Integer.parseInt(limits.split(",")[1])* 1000L;
        int maxRequest = Integer.parseInt(limits.split(",")[0]);
        rateLimiterMap.put(resourceId,new RateLimiterFactory().getRateLimiter(rateLimiterType,windowSize,maxRequest));
    }
    boolean isAllowed(String resourceId){
        return rateLimiterMap.get(resourceId).isAllowed();
    }
}


void main(){
    RateLimitingService rateLimitingService = new RateLimitingService();
    rateLimitingService.addResource("login-api",RateLimiterType.TOKEN_BUCKET,"2,6");

    for(int i = 0;i<10;i++){
        System.out.println(rateLimitingService.isAllowed("login-api"));

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}




