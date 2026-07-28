package com.ram.voixclient.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class RateLimitServiceTest {

    @Test
    void limitExpiresAfterWindow() {
        MutableClock clock = new MutableClock(Instant.parse("2026-07-20T10:00:00Z"));
        RateLimitService service = new RateLimitService(clock);

        assertThat(service.consume("login:test", 1, Duration.ofMinutes(15)).allowed()).isTrue();
        assertThat(service.check("login:test", 1, Duration.ofMinutes(15)).allowed()).isFalse();

        clock.advance(Duration.ofMinutes(16));

        assertThat(service.check("login:test", 1, Duration.ofMinutes(15)).allowed()).isTrue();
    }

    private static class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        private void advance(Duration duration) {
            instant = instant.plus(duration);
        }

        @Override
        public ZoneId getZone() {
            return ZoneId.of("UTC");
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
