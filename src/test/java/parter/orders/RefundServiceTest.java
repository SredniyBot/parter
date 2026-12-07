package parter.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import parter.seats.Seat;
import parter.testing.TestApp;

class RefundServiceTest {

    @Test
    void refundReturnsThePriceWithoutTheFee() {
        TestApp test = new TestApp();
        long orderId = test.buy(TestApp.ANNA, "2-3,2-4");

        long returned = test.app.refunds().refund(orderId);

        assertEquals(2 * TestApp.PRICE - 2 * TestApp.PRICE / 10, returned);
        assertEquals(returned, test.bank.refunds.get("pay-" + orderId));
    }

    @Test
    void refundedSeatsReturnToSale() {
        TestApp test = new TestApp();
        long orderId = test.buy(TestApp.ANNA, "2-3");

        test.app.refunds().refund(orderId);

        assertEquals(OrderStatus.REFUNDED, test.app.primary().find(orderId).orElseThrow().status());
        assertTrue(test.app.holds().isFree(TestApp.EVENT, new Seat(2, 3)));
    }

    @Test
    void unpaidOrderCannotBeRefunded() {
        TestApp test = new TestApp();
        long orderId = test.order(TestApp.ANNA, "2-3");

        assertThrows(IllegalStateException.class, () -> test.app.refunds().refund(orderId));
    }
}
