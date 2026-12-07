package parter.tickets;

import parter.seats.Seat;

/** Билет: одно место одного заказа. Цена в копейках. По коду билет узнаёт сканер на входе. */
public record Ticket(long id, long orderId, int eventId, Seat seat, long price, TicketCategory category, String code) {
}
