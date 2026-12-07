package parter.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import parter.seats.Seat;
import parter.tickets.Ticket;
import parter.tickets.TicketCategory;

class RefundCalculatorTest {

    private final RefundCalculator calculator = new RefundCalculator();

    private static Ticket ticket(TicketCategory category) {
        return new Ticket(90_001, 500, 101, new Seat(2, 3), 3_000_00, category, "10123");
    }

    @Test
    void adultTicketLosesTenPercent() {
        assertEquals(300_00, calculator.fee(ticket(TicketCategory.ADULT)));
    }

    @Test
    void preferentialTicketLosesFivePercent() {
        assertEquals(150_00, calculator.fee(ticket(TicketCategory.PREFERENTIAL)));
    }

    @Test
    void childTicketIsRefundedInFull() {
        assertEquals(0, calculator.fee(ticket(TicketCategory.CHILD)));
    }
}
