package parter.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;

import org.junit.jupiter.api.Test;

import parter.testing.TestApp;

class PaymentCallbackTest {

    @Test
    void paidOrderGetsTicketsAndLetter() {
        TestApp test = new TestApp();
        long orderId = test.order(TestApp.ANNA, "2-3,2-4");
        test.clock.advance(Duration.ofMinutes(3));

        test.pay(orderId);

        assertEquals(OrderStatus.PAID, test.app.primary().find(orderId).orElseThrow().status());
        assertEquals(2, test.app.tickets().byOrder(orderId).size());
        assertEquals(1, test.mailer.sent().size());
    }

    @Test
    void repeatedNotificationChangesNothing() {
        TestApp test = new TestApp();
        long orderId = test.buy(TestApp.ANNA, "2-3");

        test.pay(orderId);

        assertEquals(1, test.app.tickets().byOrder(orderId).size());
        assertEquals(1, test.mailer.sent().size());
    }
}
