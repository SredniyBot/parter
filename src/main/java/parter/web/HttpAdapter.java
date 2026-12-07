package parter.web;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * Принимает запросы по HTTP и передаёт их в Dispatcher. Покупатель берётся из заголовка X-User-Id:
 * в настоящем сервисе это была бы сессия, здесь упрощено, чтобы пример оставался небольшим.
 */
public class HttpAdapter {

    private final Dispatcher dispatcher;
    private final HttpServer server;

    public HttpAdapter(Dispatcher dispatcher, int port) throws IOException {
        this.dispatcher = dispatcher;
        this.server = HttpServer.create(new InetSocketAddress(port), 0);
        this.server.setExecutor(Executors.newCachedThreadPool());
        this.server.createContext("/", this::serve);
    }

    public void start() {
        server.start();
    }

    public void stop() {
        server.stop(0);
    }

    private void serve(HttpExchange exchange) throws IOException {
        String user = exchange.getRequestHeaders().getFirst("X-User-Id");
        Map<String, String> params = new HashMap<>();
        readParams(exchange.getRequestURI().getRawQuery(), params);
        readParams(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), params);
        Request request = new Request(exchange.getRequestMethod(), exchange.getRequestURI().getPath(),
                user == null ? 0 : Long.parseLong(user), params);
        Response response;
        try {
            response = dispatcher.submit(request).get();
        } catch (Exception e) {
            response = new Response(500, "Что-то пошло не так, попробуйте позже");
        }
        byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(response.status(), body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static void readParams(String text, Map<String, String> params) {
        if (text == null || text.isBlank()) {
            return;
        }
        for (String pair : text.split("&")) {
            String[] parts = pair.split("=", 2);
            params.put(URLDecoder.decode(parts[0], StandardCharsets.UTF_8),
                    parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "");
        }
    }
}
