package parter.tickets;

import parter.seats.Seat;

/** Код билета для сканеров на входе в клуб. Сканер читает только цифры. */
public final class TicketCodes {

    private TicketCodes() {
    }

    public static String codeFor(int eventId, Seat seat) {
        return "" + eventId + seat.row() + seat.number();
    }
}
