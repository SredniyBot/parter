package parter.web;

import java.util.stream.Collectors;

import parter.orders.Order;
import parter.orders.OrdersQuery;
import parter.seats.Seat;
import parter.users.User;
import parter.users.Users;
import parter.util.Json;

/** Личный кабинет: GET /api/my/orders. Покупатель берётся из сессии. */
public class MyOrdersHandler implements Handler {

    private final OrdersQuery orders;
    private final Users users;

    public MyOrdersHandler(OrdersQuery orders, Users users) {
        this.orders = orders;
        this.users = users;
    }

    @Override
    public Response handle(Request request) {
        if (request.userId() == 0) {
            return new Response(401, "войдите, чтобы увидеть заказы");
        }
        User user = users.get(request.userId());
        String items = orders.myOrders(user.id()).stream().map(this::json).collect(Collectors.joining(", "));
        return Response.ok("{\"name\": " + Json.quote(user.name()) + ", \"email\": " + Json.quote(user.email())
                + ", \"orders\": [" + items + "]}");
    }

    private String json(Order order) {
        String seats = order.seats().stream().map(Seat::toString).collect(Collectors.joining(", "));
        return "{\"id\": " + order.id() + ", \"event\": " + order.eventId() + ", \"seats\": " + Json.quote(seats)
                + ", \"total\": " + order.total() + ", \"status\": " + Json.quote(order.status().name()) + "}";
    }
}
