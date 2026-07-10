package com.kleiverun.jobtracker.service;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service    
public class RateLimitService {

    // One bucket per client IP address
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration REFILL_PERIOD = Duration.ofMinutes(1);

    /**
     * Consumes one token for the given key.
     * Returns true if the request is allowed, false if the limit is exceeded.
     */
    public boolean tryConsume(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> newBucket());
        return bucket.tryConsume(1);
    }

    private Bucket newBucket() {
        Bandwidth limit = Bandwidth.builder()
                .capacity(MAX_ATTEMPTS)
                .refillGreedy(MAX_ATTEMPTS, REFILL_PERIOD)
                .build();

        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
    /**
     * Clears all buckets. Intended for tests, so each test starts with a clean slate.
     */
    public void reset() {
        buckets.clear();
    }
}