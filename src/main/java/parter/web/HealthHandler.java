package parter.web;

/** Проверка здоровья: GET /health. По ней балансировщик решает, слать ли запросы на этот экземпляр. */
public class HealthHandler implements Handler {

    @Override
    public Response handle(Request request) {
        return Response.ok("ok");
    }
}
