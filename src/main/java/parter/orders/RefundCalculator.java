package parter.orders;

import parter.tickets.Ticket;

/** Сбор, который удерживается при возврате билета. Зависит от категории билета. */
public class RefundCalculator {

    public long fee(Ticket ticket) {
        return switch (ticket.category()) {
            case ADULT -> ticket.price() / 10;
            case PREFERENTIAL -> ticket.price() / 20;
            case CHILD -> 0;
        };
    }
}
