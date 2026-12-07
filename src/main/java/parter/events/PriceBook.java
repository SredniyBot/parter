package parter.events;

import java.util.HashMap;
import java.util.Map;

/** Цены событий по зонам зала, в копейках. */
public class PriceBook {

    private final Map<Integer, Map<String, Long>> prices = new HashMap<>();

    public synchronized void publish(int eventId, Map<String, Long> priceByZone) {
        prices.put(eventId, Map.copyOf(priceByZone));
    }

    public synchronized long price(int eventId, String zoneName) {
        Map<String, Long> byZone = prices.get(eventId);
        if (byZone == null || !byZone.containsKey(zoneName)) {
            throw new IllegalStateException("нет цены: событие " + eventId + ", зона " + zoneName);
        }
        return byZone.get(zoneName);
    }

    public synchronized Map<String, Long> of(int eventId) {
        return prices.getOrDefault(eventId, Map.of());
    }
}
