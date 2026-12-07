package parter.orders;

import java.time.Instant;
import java.util.List;

import parter.seats.Seat;
import parter.tickets.TicketCategory;

/**
 * Заказ. total — сумма в копейках. holdUntil — до какого момента за заказом держатся места.
 * paymentId — номер платежа в банке.
 */
public record Order(long id, long userId, int eventId, List<Seat> seats, TicketCategory category, long total,
                    OrderStatus status, Instant createdAt, Instant holdUntil, String paymentId) {

    public Order with(OrderStatus newStatus) {
        return new Order(id, userId, eventId, seats, category, total, newStatus, createdAt, holdUntil, paymentId);
    }
}
