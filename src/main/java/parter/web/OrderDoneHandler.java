package parter.web;

import java.util.Optional;

import parter.orders.Order;
import parter.orders.OrdersQuery;

/** Страница, на которую банк возвращает покупателя после оплаты: GET /orders/{номер}/done. */
public class OrderDoneHandler implements Handler {

    private final OrdersQuery orders;

    public OrderDoneHandler(OrdersQuery orders) {
        this.orders = orders;
    }

    @Override
    public Response handle(Request request) {
        long orderId = Long.parseLong(request.segment(1));
        Optional<Order> order = orders.find(orderId);
        if (order.isEmpty() || order.get().userId() != request.userId()) {
            return new Response(404, "Заказ не найден");
        }
        return Response.ok("Спасибо за покупку! Заказ № " + orderId + ". Билеты придут на почту.");
    }
}
