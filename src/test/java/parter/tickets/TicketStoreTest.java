package parter.tickets;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import parter.seats.Seat;
import parter.testing.TestApp;

class TicketStoreTest {

    @Test
    void savedTicketIsReadBack() {
        TicketStore store = new TicketStore(TestApp.newTicketFile());
        Ticket ticket = new Ticket(90_001, 500, 101, new Seat(2, 3), 1_500_00, TicketCategory.CHILD, "10123");

        store.append(ticket);

        assertEquals(List.of(ticket), store.byOrder(500));
    }
}
