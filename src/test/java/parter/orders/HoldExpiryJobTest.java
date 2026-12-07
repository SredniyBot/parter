package parter.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import parter.seats.Seat;
import parter.testing.TestApp;

class HoldExpiryJobTest {

    @Test
    void unpaidOrderIsCancelledWhenTheHoldExpires() {
        TestApp test = new TestApp();
        long orderId = test.order(TestApp.ANNA, "2-3");

        test.clock.advance(Duration.ofMinutes(16));
        test.app.holdExpiryJob().run();

        assertEquals(OrderStatus.CANCELLED, test.app.primary().find(orderId).orElseThrow().status());
        assertTrue(test.app.holds().isFree(TestApp.EVENT, new Seat(2, 3)));
    }

    @Test
    void orderWithinTheHoldIsKept() {
        TestApp test = new TestApp();
        long orderId = test.order(TestApp.ANNA, "2-3");

        test.clock.advance(Duration.ofMinutes(14));
        test.app.holdExpiryJob().run();

        assertEquals(OrderStatus.AWAITING_PAYMENT, test.app.primary().find(orderId).orElseThrow().status());
    }
}
