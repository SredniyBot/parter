package parter.notify;

import parter.events.Event;
import parter.events.EventCatalog;
import parter.orders.Order;
import parter.orders.OrderStatus;
import parter.orders.OrderStore;
import parter.payments.BankClient;
import parter.users.Users;
import parter.util.Log;

/** Организатор отменяет событие: покупателям уходит письмо, деньги возвращаются полностью. */
public class CancellationService {

    private final EventCatalog events;
    private final OrderStore orders;
    private final Users users;
    private final Mailer mailer;
    private final BankClient bank;

    public CancellationService(EventCatalog events, OrderStore orders, Users users, Mailer mailer, BankClient bank) {
        this.events = events;
        this.orders = orders;
        this.users = users;
        this.mailer = mailer;
        this.bank = bank;
    }

    /** Возвращает число покупателей, которым ушло письмо. */
    public int cancel(int eventId) {
        Event event = events.get(eventId);
        events.put(event.cancel());
        int letters = 0;
        for (Order order : orders.all()) {
            if (order.eventId() == eventId && order.status() == OrderStatus.PAID) {
                mailer.send(new Mail(users.get(order.userId()).email(), "Событие отменено: " + event.title(),
                        "К сожалению, «" + event.title() + "» отменено. Деньги вернутся на карту в течение 10 дней."));
                bank.refund(order.paymentId(), order.total());
                orders.save(order.with(OrderStatus.REFUNDED));
                letters++;
            }
        }
        Log.info("events", "событие " + eventId + " отменено, писем: " + letters);
        return letters;
    }
}
