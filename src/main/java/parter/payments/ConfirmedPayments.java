package parter.payments;

import java.util.HashSet;
import java.util.Set;

/** Заказы, оплату которых банк подтвердил в выписке. */
public class ConfirmedPayments {

    private final Set<Long> orderIds = new HashSet<>();

    public synchronized void add(long orderId) {
        orderIds.add(orderId);
    }

    public synchronized boolean contains(long orderId) {
        return orderIds.contains(orderId);
    }

    public synchronized int count() {
        return orderIds.size();
    }
}
