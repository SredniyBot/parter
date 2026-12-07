package parter.notify;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import parter.util.Json;
import parter.util.Log;

/** Настоящая отправка: письмо уходит в почтовый шлюз, шлюз доставляет его покупателю. */
public class GatewayMailer implements Mailer {

    private final HttpClient http = HttpClient.newHttpClient();
    private final String url;
    private final String key;

    public GatewayMailer(String url, String key) {
        this.url = url;
        this.key = key;
    }

    @Override
    public void send(Mail mail) {
        String body = "{\"to\": " + Json.quote(mail.to()) + ", \"subject\": " + Json.quote(mail.subject())
                + ", \"text\": " + Json.quote(mail.text()) + "}";
        HttpRequest request = HttpRequest.newBuilder(URI.create(url + "/send"))
                .header("Authorization", "Bearer " + key)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(10))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 300) {
                Log.warn("mail", "шлюз ответил " + response.statusCode() + " на письмо для " + mail.to());
            }
        } catch (IOException e) {
            Log.warn("mail", "шлюз недоступен, письмо для " + mail.to() + " не отправлено");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
