package com.interview.modernjava.ratelimit;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class RateLimitService {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final Map<String, Long> lastAccessTime = new ConcurrentHashMap<>();
    private final ReentrantLock cleanupLock = new ReentrantLock();
    private final ScheduledExecutorService virtualThreadScheduler;

    @Value("${rate-limiting.default.capacity:10}")
    private long defaultCapacity;

    @Value("${rate-limiting.default.refill-tokens:10}")
    private long defaultRefillTokens;

    @Value("${rate-limiting.default.refill-period-seconds:1}")
    private long defaultRefillPeriodSeconds;

    public RateLimitService() {
        this.virtualThreadScheduler = Executors.newScheduledThreadPool(1, Thread.ofVirtual().factory());
    }

    @PostConstruct
    public void init() {
        virtualThreadScheduler.scheduleWithFixedDelay(this::cleanupExpiredBuckets, 5, 5, TimeUnit.MINUTES);
    }

    public boolean tryConsume(String key) {
        return tryConsume(key, 1);
    }

    public boolean tryConsume(String key, int tokens) {
        Bucket bucket = resolveBucket(key);
        lastAccessTime.put(key, System.currentTimeMillis());
        return bucket.tryConsume(tokens);
    }

    public boolean tryConsumeAsync(String key) {
        return Thread.currentThread().isVirtual() 
            ? tryConsumeWithVirtualThread(key)
            : tryConsume(key);
    }

    private boolean tryConsumeWithVirtualThread(String key) {
        try {
            Thread.startVirtualThread(() -> {
                Bucket bucket = resolveBucket(key);
                lastAccessTime.put(key, System.currentTimeMillis());
            }).join();
            return resolveBucket(key).tryConsume(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    public long getAvailableTokens(String key) {
        return resolveBucket(key).getAvailableTokens();
    }

    public Bucket createBucket(long capacity, long refillTokens, long refillPeriodSeconds) {
        Bandwidth limit = Bandwidth.classic(
            capacity,
            Refill.intervally(refillTokens, Duration.ofSeconds(refillPeriodSeconds))
        );
        return Bucket.builder()
            .addLimit(limit)
            .build();
    }

    private Bucket resolveBucket(String key) {
        return buckets.computeIfAbsent(key, k -> 
            createBucket(defaultCapacity, defaultRefillTokens, defaultRefillPeriodSeconds)
        );
    }

    private void cleanupExpiredBuckets() {
        if (cleanupLock.tryLock()) {
            try {
                long currentTime = System.currentTimeMillis();
                long expirationTime = 10 * 60 * 1000; // 10 minutes
                
                lastAccessTime.entrySet().removeIf(entry -> {
                    if (currentTime - entry.getValue() > expirationTime) {
                        buckets.remove(entry.getKey());
                        return true;
                    }
                    return false;
                });
            } finally {
                cleanupLock.unlock();
            }
        }
    }

    public void shutdown() {
        virtualThreadScheduler.shutdown();
        try {
            if (!virtualThreadScheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                virtualThreadScheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            virtualThreadScheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}