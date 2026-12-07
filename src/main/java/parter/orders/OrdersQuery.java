package parter.orders;

import java.util.List;
import java.util.Optional;

/** Чтение заказов для страниц сайта. Читает с копии, чтобы не нагружать основную базу. */
public class OrdersQuery {

    private final OrderStore replica;

    public OrdersQuery(OrderStore replica) {
        this.replica = replica;
    }

    public List<Order> myOrders(long userId) {
        return replica.byUser(userId);
    }

    public Optional<Order> find(long orderId) {
        return replica.find(orderId);
    }
}
