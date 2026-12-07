package parter.gate;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import parter.testing.TestApp;
import parter.tickets.Ticket;

class GateScannerTest {

    @Test
    void ticketOpensTheGateOnce() {
        TestApp test = new TestApp();
        long orderId = test.buy(TestApp.ANNA, "2-3");
        Ticket ticket = test.app.tickets().byOrder(orderId).get(0);
        GateScanner scanner = new GateScanner(TestApp.EVENT, test.app.tickets());

        assertEquals(GateScanner.Result.ACCEPTED, scanner.scan(ticket.code()));
        assertEquals(GateScanner.Result.ALREADY_USED, scanner.scan(ticket.code()));
    }

    @Test
    void unknownCodeIsRefused() {
        TestApp test = new TestApp();
        GateScanner scanner = new GateScanner(TestApp.EVENT, test.app.tickets());

        assertEquals(GateScanner.Result.UNKNOWN, scanner.scan("000000"));
    }
}
