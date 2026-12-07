package parter.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import parter.testing.TestApp;

class MyOrdersHandlerTest {

    @Test
    void buyerSeesOwnOrders() {
        TestApp test = new TestApp();
        long orderId = test.buy(TestApp.ANNA, "2-3,2-4");

        Response response = test.app.dispatcher().handle(Request.get("/api/my/orders", TestApp.ANNA));

        assertEquals(200, response.status());
        assertTrue(response.body().contains("\"id\": " + orderId), response.body());
        assertTrue(response.body().contains("anna@example.com"), response.body());
    }

    @Test
    void guestIsAskedToLogIn() {
        TestApp test = new TestApp();

        Response response = test.app.dispatcher().handle(Request.get("/api/my/orders", 0));

        assertEquals(401, response.status());
    }
}
