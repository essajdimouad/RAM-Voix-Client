package com.ram.voixclient.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitService {

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final Clock clock;

    public RateLimitService(Clock clock) {
        this.clock = clock;
    }

    public RateLimitResult check(String key, int maxAttempts, Duration windowDuration) {
        Window window = activeWindow(key, windowDuration);
        int remaining = Math.max(0, maxAttempts - window.count);
        return new RateLimitResult(window.count < maxAttempts, remaining, retryAfter(window));
    }

    public RateLimitResult consume(String key, int maxAttempts, Duration windowDuration) {
        Window window = activeWindow(key, windowDuration);
        window.count++;
        int remaining = Math.max(0, maxAttempts - window.count);
        return new RateLimitResult(window.count <= maxAttempts, remaining, retryAfter(window));
    }

    public void reset(String key) {
        windows.remove(key);
    }

    private Window activeWindow(String key, Duration windowDuration) {
        Instant now = clock.instant();
        return windows.compute(key, (ignored, existing) -> {
            if (existing == null || !existing.expiresAt.isAfter(now)) {
                return new Window(0, now.plus(windowDuration));
            }
            return existing;
        });
    }

    private long retryAfter(Window window) {
        return Math.max(1, Duration.between(clock.instant(), window.expiresAt).toSeconds());
    }

    private static class Window {
        private int count;
        private final Instant expiresAt;

        private Window(int count, Instant expiresAt) {
            this.count = count;
            this.expiresAt = expiresAt;
        }
    }

    public record RateLimitResult(boolean allowed, int remaining, long retryAfterSeconds) {
    }
}
