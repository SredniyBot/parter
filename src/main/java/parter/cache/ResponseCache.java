package parter.cache;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import parter.web.Request;
import parter.web.Response;

/** Кеш ответов. Успешный ответ на запрос хранится lifetime и отдаётся без обращения к обработчику. */
public class ResponseCache {

    private record Entry(Response response, Instant until) {
    }

    private final Map<String, Entry> entries = new ConcurrentHashMap<>();
    private final Clock clock;
    private final Duration lifetime;

    public ResponseCache(Clock clock, Duration lifetime) {
        this.clock = clock;
        this.lifetime = lifetime;
    }

    public Response get(Request request, Supplier<Response> handler) {
        String key = request.method() + " " + request.path();
        Instant now = clock.instant();
        Entry entry = entries.get(key);
        if (entry != null && now.isBefore(entry.until())) {
            return entry.response();
        }
        Response response = handler.get();
        if (response.status() == 200) {
            entries.put(key, new Entry(response, now.plus(lifetime)));
        }
        return response;
    }
}
