package parter.events;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Афиша: все события по номерам. */
public class EventCatalog {

    private final Map<Integer, Event> events = new LinkedHashMap<>();

    public synchronized void put(Event event) {
        events.put(event.id(), event);
    }

    public synchronized Event get(int id) {
        Event event = events.get(id);
        if (event == null) {
            throw new IllegalArgumentException("нет события " + id);
        }
        return event;
    }

    public synchronized List<Event> all() {
        return new ArrayList<>(events.values());
    }
}
