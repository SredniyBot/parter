package parter.web;

import java.util.stream.Collectors;

import parter.events.Event;
import parter.events.EventCatalog;
import parter.util.Json;

/** Афиша: GET /api/events. */
public class CatalogHandler implements Handler {

    private final EventCatalog events;

    public CatalogHandler(EventCatalog events) {
        this.events = events;
    }

    @Override
    public Response handle(Request request) {
        String items = events.all().stream().filter(event -> !event.cancelled()).map(this::json)
                .collect(Collectors.joining(", "));
        return Response.ok("[" + items + "]");
    }

    private String json(Event event) {
        return "{\"id\": " + event.id() + ", \"title\": " + Json.quote(event.title())
                + ", \"venue\": " + Json.quote(event.venue().name())
                + ", \"start\": " + Json.quote(event.start().atZone(event.venue().zone()).toLocalDateTime().toString())
                + "}";
    }
}
