package parter.partners;

import java.time.LocalDate;
import java.util.List;

import parter.events.Event;
import parter.events.EventCatalog;
import parter.orders.Order;
import parter.orders.OrderStatus;
import parter.orders.OrderStore;

/** Раздел «Продажи» в кабинете площадки: все оплаченные заказы на её события за день. */
public class SalesReport {

    private final OrderStore orders;
    private final EventCatalog events;

    public SalesReport(OrderStore orders, EventCatalog events) {
        this.orders = orders;
        this.events = events;
    }

    public List<Order> rows(int venueId, LocalDate day) {
        return orders.all().stream().filter(order -> soldOn(order, venueId, day)).toList();
    }

    public long total(int venueId, LocalDate day) {
        return rows(venueId, day).stream().mapToLong(Order::total).sum();
    }

    private boolean soldOn(Order order, int venueId, LocalDate day) {
        Event event = events.get(order.eventId());
        return event.venue().id() == venueId && order.status() == OrderStatus.PAID
                && order.createdAt().atZone(event.venue().zone()).toLocalDate().equals(day);
    }
}
