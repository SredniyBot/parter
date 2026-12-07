package parter.orders;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Копия базы заказов для чтения. Сама не пишет: догоняет основную базу по её журналу. */
public class ReplicaOrderStore implements OrderStore {

    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private int applied;

    @Override
    public void save(Order order) {
        throw new UnsupportedOperationException("копия только для чтения");
    }

    @Override
    public synchronized Optional<Order> find(long id) {
        return Optional.ofNullable(orders.get(id));
    }

    @Override
    public synchronized List<Order> byUser(long userId) {
        return orders.values().stream().filter(order -> order.userId() == userId).toList();
    }

    @Override
    public synchronized List<Order> all() {
        return new ArrayList<>(orders.values());
    }

    /** Применяет записи журнала основной базы, которых в копии ещё нет. */
    public synchronized void catchUp(PrimaryOrderStore primary) {
        for (Order order : primary.journalFrom(applied)) {
            orders.put(order.id(), order);
            applied++;
        }
    }

    /** Сколько записей журнала копия ещё не применила. */
    public synchronized int lag(PrimaryOrderStore primary) {
        return primary.journalSize() - applied;
    }
}
