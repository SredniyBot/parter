package parter.events;

import java.time.Instant;

/** Событие на площадке. Начало хранится моментом времени, без часового пояса. */
public record Event(int id, String title, Venue venue, Instant start, boolean cancelled) {

    public Event cancel() {
        return new Event(id, title, venue, start, true);
    }
}
