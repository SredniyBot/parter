package parter.partners;

import java.time.LocalDate;
import java.util.List;

import parter.orders.Order;
import parter.payments.ConfirmedPayments;

/**
 * Отчёт агента: по нему «Партер» перечисляет деньги площадке. В отчёт идут только заказы,
 * оплату которых банк подтвердил в выписке (см. Reconciliation).
 */
public class AgentReport {

    private final SalesReport sales;
    private final ConfirmedPayments confirmed;

    public AgentReport(SalesReport sales, ConfirmedPayments confirmed) {
        this.sales = sales;
        this.confirmed = confirmed;
    }

    public List<Order> rows(int venueId, LocalDate day) {
        return sales.rows(venueId, day).stream().filter(order -> confirmed.contains(order.id())).toList();
    }

    public long total(int venueId, LocalDate day) {
        return rows(venueId, day).stream().mapToLong(Order::total).sum();
    }
}
