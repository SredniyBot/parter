package parter.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpServer;

class HttpBankClientTest {

    @Test
    void createPaymentSendsOrderAndAmount() throws Exception {
        AtomicReference<String> received = new AtomicReference<>();
        HttpServer bank = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        bank.createContext("/payments", exchange -> {
            received.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] answer = "{\"id\": \"pay-77\", \"page\": \"https://bank.example/pay/77\"}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, answer.length);
            exchange.getResponseBody().write(answer);
            exchange.close();
        });
        bank.start();
        try {
            HttpBankClient client = new HttpBankClient("http://localhost:" + bank.getAddress().getPort(), "test-key");

            PaymentSession session = client.createPayment(77, 3_000_00, Duration.ofMinutes(20));

            assertEquals("pay-77", session.paymentId());
            assertTrue(received.get().contains("\"order\": 77") && received.get().contains("\"amount\": 300000"),
                    received.get());
        } finally {
            bank.stop(0);
        }
    }
}
