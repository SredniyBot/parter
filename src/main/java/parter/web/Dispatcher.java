package parter.web;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Pattern;

import parter.cache.ResponseCache;

/**
 * Находит обработчик по методу и пути и выполняет запрос в одном из рабочих потоков.
 * В пути маршрута «{id}» означает любую часть без косой черты.
 */
public class Dispatcher {

    private record Route(String method, Pattern path, Handler handler, boolean cached) {
    }

    private final List<Route> routes = new ArrayList<>();
    private final ExecutorService workers = Executors.newFixedThreadPool(20);
    private final ResponseCache cache;

    public Dispatcher(ResponseCache cache) {
        this.cache = cache;
    }

    public void route(String method, String path, Handler handler) {
        routes.add(new Route(method, pattern(path), handler, false));
    }

    /** Маршрут, ответы которого кешируются. */
    public void cached(String method, String path, Handler handler) {
        routes.add(new Route(method, pattern(path), handler, true));
    }

    /** Ставит запрос в очередь к рабочим потокам. */
    public Future<Response> submit(Request request) {
        return workers.submit(() -> handle(request));
    }

    /** Выполняет запрос в текущем потоке. */
    public Response handle(Request request) {
        for (Route route : routes) {
            if (route.method().equals(request.method()) && route.path().matcher(request.path()).matches()) {
                if (route.cached()) {
                    return cache.get(request, () -> route.handler().handle(request));
                }
                return route.handler().handle(request);
            }
        }
        return new Response(404, "нет такой страницы");
    }

    public void shutdown() {
        workers.shutdownNow();
    }

    private static Pattern pattern(String path) {
        return Pattern.compile(path.replaceAll("\\{[^/]+}", "[^/]+"));
    }
}
