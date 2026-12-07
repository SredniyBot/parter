package parter.payments;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import parter.util.Json;

/** Банк по HTTP. Запросы и ответы в JSON. */
public class HttpBankClient implements BankClient {

    private final HttpClient http = HttpClient.newHttpClient();
    private final String url;
    private final String key;

    public HttpBankClient(String url, String key) {
        this.url = url;
        this.key = key;
    }

    @Override
    public PaymentSession createPayment(long orderId, long amount, Duration pageLifetime) {
        String body = "{\"order\": " + orderId + ", \"amount\": " + amount
                + ", \"lifetimeSeconds\": " + pageLifetime.toSeconds() + "}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/payments"))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        Map<String, Object> answer = Json.parseObject(send(request));
        return new PaymentSession((String) answer.get("id"), (String) answer.get("page"));
    }

    @Override
    public void refund(String paymentId, long amount) {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/payments/" + paymentId + "/refund"))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"amount\": " + amount + "}"))
                .timeout(Duration.ofSeconds(10))
                .build();
        send(request);
    }

    @Override
    @SuppressWarnings("unchecked")
    public StatementPage statement(String account, LocalDate day, int page) {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create(url + "/statement?account=" + account + "&date=" + day + "&page=" + page))
                .header("Authorization", "Bearer " + key)
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        Map<String, Object> answer = Json.parseObject(send(request));
        List<BankOperation> items = new ArrayList<>();
        for (Object item : (List<Object>) answer.get("items")) {
            Map<String, Object> fields = (Map<String, Object>) item;
            items.add(new BankOperation((String) fields.get("payment"), (Long) fields.get("order"),
                    (Long) fields.get("amount"), Instant.parse((String) fields.get("time"))));
        }
        long pageNumber = (Long) answer.getOrDefault("page", 1L);
        long pages = (Long) answer.getOrDefault("pages", 1L);
        return new StatementPage(items, (int) pageNumber, (int) pages);
    }

    private String send(HttpRequest request) {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                throw new BankException("банк ответил " + response.statusCode() + ": " + response.body());
            }
            return response.body();
        } catch (IOException e) {
            throw new BankException("банк недоступен", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BankException("запрос в банк прерван", e);
        }
    }
}
