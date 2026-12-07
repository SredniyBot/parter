package parter.orders;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Основная база заказов. Каждая запись попадает ещё и в журнал: по нему догоняет копия для чтения. */
public class PrimaryOrderStore implements OrderStore {

    private final Map<Long, Order> orders = new LinkedHashMap<>();
    private final List<Order> journal = new ArrayList<>();

    @Override
    public synchronized void save(Order order) {
        orders.put(order.id(), order);
        journal.add(order);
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

    /** Записи журнала начиная с position. */
    public synchronized List<Order> journalFrom(int position) {
        return new ArrayList<>(journal.subList(position, journal.size()));
    }

    public synchronized int journalSize() {
        return journal.size();
    }
}
