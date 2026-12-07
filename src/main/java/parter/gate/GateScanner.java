package parter.gate;

import java.util.HashSet;
import java.util.Set;

import parter.tickets.Ticket;
import parter.tickets.TicketStore;
import parter.util.Log;

/** Сканер на входе в клуб. Перед событием загружает коды проданных билетов и пускает по каждому один раз. */
public class GateScanner {

    public enum Result {
        ACCEPTED, ALREADY_USED, UNKNOWN
    }

    private final int eventId;
    private final Set<String> valid = new HashSet<>();
    private final Set<String> used = new HashSet<>();

    public GateScanner(int eventId, TicketStore tickets) {
        this.eventId = eventId;
        for (Ticket ticket : tickets.byEvent(eventId)) {
            valid.add(ticket.code());
        }
    }

    public synchronized Result scan(String code) {
        Result result;
        if (!valid.contains(code)) {
            result = Result.UNKNOWN;
        } else if (!used.add(code)) {
            result = Result.ALREADY_USED;
        } else {
            result = Result.ACCEPTED;
        }
        Log.info("gate", "событие " + eventId + ", код " + code + ": " + result);
        return result;
    }
}
