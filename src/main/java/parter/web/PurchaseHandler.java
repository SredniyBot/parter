package parter.web;

import java.util.Arrays;
import java.util.List;

import parter.orders.OrderService;
import parter.orders.SeatTakenException;
import parter.payments.BankException;
import parter.seats.Seat;
import parter.tickets.TicketCategory;
import parter.util.Json;

/** Покупка: POST /api/orders, параметры event и seats («7-14,7-15»). В ответе адрес страницы банка. */
public class PurchaseHandler implements Handler {

    private final OrderService orders;

    public PurchaseHandler(OrderService orders) {
        this.orders = orders;
    }

    @Override
    public Response handle(Request request) {
        if (request.userId() == 0) {
            return new Response(401, "войдите, чтобы купить билет");
        }
        List<Seat> seats = Arrays.stream(request.param("seats").split(",")).map(Seat::parse).toList();
        TicketCategory category = TicketCategory.valueOf(request.params().getOrDefault("category", "ADULT"));
        try {
            OrderService.Placed placed = orders.placeOrder(request.userId(), Integer.parseInt(request.param("event")),
                    seats, category);
            return new Response(201, "{\"order\": " + placed.orderId() + ", \"pay\": " + Json.quote(placed.payUrl()) + "}");
        } catch (SeatTakenException e) {
            return new Response(409, e.getMessage());
        } catch (BankException e) {
            return new Response(502, "банк не отвечает, попробуйте позже");
        }
    }
}
