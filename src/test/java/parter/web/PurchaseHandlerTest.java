package parter.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;

import parter.testing.TestApp;

class PurchaseHandlerTest {

    private static Request purchase(long userId, String seats) {
        return Request.post("/api/orders", userId, Map.of("event", String.valueOf(TestApp.EVENT), "seats", seats));
    }

    @Test
    void purchaseLeadsToTheBankPage() throws Exception {
        TestApp test = new TestApp();

        Response response = test.app.dispatcher().submit(purchase(TestApp.ANNA, "2-3")).get();

        assertEquals(201, response.status());
        assertTrue(response.body().contains("https://bank.example/pay/"), response.body());
    }

    @Test
    void takenSeatIsRefused() {
        TestApp test = new TestApp();
        test.app.dispatcher().handle(purchase(TestApp.ANNA, "2-3"));

        Response response = test.app.dispatcher().handle(purchase(TestApp.BORIS, "2-3"));

        assertEquals(409, response.status());
    }
}
