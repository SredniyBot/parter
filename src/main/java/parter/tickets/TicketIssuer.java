package parter.tickets;

import java.util.ArrayList;
import java.util.List;

import parter.events.Event;
import parter.events.EventCatalog;
import parter.events.PriceBook;
import parter.orders.Order;
import parter.seats.Seat;

/** Выпускает билеты по оплаченному заказу: по билету на место. */
public class TicketIssuer {

    private final TicketStore store;
    private final EventCatalog events;
    private final PriceBook prices;

    public TicketIssuer(TicketStore store, EventCatalog events, PriceBook prices) {
        this.store = store;
        this.events = events;
        this.prices = prices;
    }

    public List<Ticket> issue(Order order) {
        Event event = events.get(order.eventId());
        List<Ticket> tickets = new ArrayList<>();
        for (Seat seat : order.seats()) {
            long price = prices.price(event.id(), event.venue().zoneOf(seat));
            Ticket ticket = new Ticket(store.nextId(), order.id(), event.id(), seat, price, order.category(),
                    TicketCodes.codeFor(event.id(), seat));
            store.append(ticket);
            tickets.add(ticket);
        }
        return tickets;
    }
}
