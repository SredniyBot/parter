package parter.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import parter.testing.TestApp;

class OrderDoneHandlerTest {

    @Test
    void pageThanksForThePaidOrder() {
        TestApp test = new TestApp();
        long orderId = test.buy(TestApp.ANNA, "2-3");

        Response response = test.app.dispatcher().handle(Request.get("/orders/" + orderId + "/done", TestApp.ANNA));

        assertEquals(200, response.status());
        assertTrue(response.body().contains("Заказ № " + orderId), response.body());
    }

    @Test
    void unknownOrderIsNotFound() {
        TestApp test = new TestApp();

        Response response = test.app.dispatcher().handle(Request.get("/orders/777/done", TestApp.ANNA));

        assertEquals(404, response.status());
    }
}
