package parter.orders;

import parter.payments.BankClient;
import parter.seats.SeatHolds;
import parter.tickets.Ticket;
import parter.tickets.TicketStore;
import parter.util.Log;

/** Возврат заказа: считает сбор, возвращает деньги через банк, отдаёт места в продажу. */
public class RefundService {

    private final OrderStore orders;
    private final TicketStore tickets;
    private final RefundCalculator calculator;
    private final BankClient bank;
    private final SeatHolds holds;

    public RefundService(OrderStore orders, TicketStore tickets, RefundCalculator calculator, BankClient bank,
                         SeatHolds holds) {
        this.orders = orders;
        this.tickets = tickets;
        this.calculator = calculator;
        this.bank = bank;
        this.holds = holds;
    }

    /** Возвращает сумму, которая ушла покупателю, в копейках. */
    public long refund(long orderId) {
        Order order = orders.find(orderId).orElseThrow(() -> new IllegalArgumentException("нет заказа " + orderId));
        if (order.status() != OrderStatus.PAID) {
            throw new IllegalStateException("заказ " + orderId + " нельзя вернуть: " + order.status());
        }
        long fee = 0;
        for (Ticket ticket : tickets.byOrder(orderId)) {
            fee += calculator.fee(ticket);
        }
        long amount = order.total() - fee;
        bank.refund(order.paymentId(), amount);
        orders.save(order.with(OrderStatus.REFUNDED));
        holds.giveBack(orderId);
        Log.info("refunds", "заказ " + orderId + ": возврат " + amount + ", сбор " + fee);
        return amount;
    }
}
