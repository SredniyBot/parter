package parter.orders;

import java.util.List;
import java.util.stream.Collectors;

import parter.notify.Mail;
import parter.notify.Mailer;
import parter.seats.SeatHolds;
import parter.tickets.Ticket;
import parter.tickets.TicketIssuer;
import parter.users.Users;
import parter.util.Log;

/** Уведомление банка «оплачено»: заказ становится оплаченным, выпускаются билеты, уходит письмо. */
public class PaymentCallback {

    private final OrderStore orders;
    private final SeatHolds holds;
    private final TicketIssuer issuer;
    private final Mailer mailer;
    private final Users users;

    public PaymentCallback(OrderStore orders, SeatHolds holds, TicketIssuer issuer, Mailer mailer, Users users) {
        this.orders = orders;
        this.holds = holds;
        this.issuer = issuer;
        this.mailer = mailer;
        this.users = users;
    }

    public void paid(long orderId, String paymentId, long amount) {
        Order order = orders.find(orderId).orElseThrow(() -> new IllegalArgumentException("нет заказа " + orderId));
        if (order.status() == OrderStatus.PAID) {
            return;                    // банк прислал уведомление повторно
        }
        if (order.status() == OrderStatus.CANCELLED) {
            Log.warn("payments", "платёж по отменённому заказу " + orderId + ", пропускаем");
            return;
        }
        orders.save(order.with(OrderStatus.PAID));
        holds.sell(order.eventId(), order.seats(), orderId);
        List<Ticket> tickets = issuer.issue(order);
        String codes = tickets.stream().map(Ticket::code).collect(Collectors.joining(", "));
        mailer.send(new Mail(users.get(order.userId()).email(), "Ваши билеты, заказ № " + orderId,
                "Оплата получена. Коды билетов: " + codes));
        Log.info("payments", "заказ " + orderId + " оплачен, платёж " + paymentId + ", сумма " + amount);
    }
}
