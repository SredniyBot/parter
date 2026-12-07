package parter.cache;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import parter.testing.TestClock;
import parter.web.Request;
import parter.web.Response;

class ResponseCacheTest {

    private final TestClock clock = new TestClock(Instant.parse("2026-11-10T09:00:00Z"));
    private final ResponseCache cache = new ResponseCache(clock, Duration.ofSeconds(30));
    private final AtomicInteger calls = new AtomicInteger();

    private Response events() {
        return cache.get(Request.get("/api/events", 0), () -> Response.ok("афиша " + calls.incrementAndGet()));
    }

    @Test
    void secondRequestDoesNotReachTheHandler() {
        events();
        Response second = events();

        assertEquals("афиша 1", second.body());
        assertEquals(1, calls.get());
    }

    @Test
    void entryLivesThirtySeconds() {
        events();
        clock.advance(Duration.ofSeconds(31));
        Response later = events();

        assertEquals("афиша 2", later.body());
    }
}
