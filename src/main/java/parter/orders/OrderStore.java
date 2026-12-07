package parter.orders;

import java.util.List;
import java.util.Optional;

/** Хранилище заказов. */
public interface OrderStore {

    void save(Order order);

    Optional<Order> find(long id);

    List<Order> byUser(long userId);

    List<Order> all();
}
