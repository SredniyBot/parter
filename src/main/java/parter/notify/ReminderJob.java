package parter.notify;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import parter.events.Event;
import parter.events.EventCatalog;
import parter.orders.Order;
import parter.orders.OrderStatus;
import parter.orders.OrderStore;
import parter.users.Users;

/** Раз в час рассылает напоминания покупателям событий, до которых осталось меньше суток. */
public class ReminderJob implements Runnable {

    private final EventCatalog events;
    private final OrderStore orders;
    private final Users users;
    private final Mailer mailer;
    private final Clock clock;
    private final ReminderMail template = new ReminderMail();
    private final Set<Long> remindedOrders = new HashSet<>();

    public ReminderJob(EventCatalog events, OrderStore orders, Users users, Mailer mailer, Clock clock) {
        this.events = events;
        this.orders = orders;
        this.users = users;
        this.mailer = mailer;
        this.clock = clock;
    }

    @Override
    public void run() {
        Instant now = clock.instant();
        for (Order order : orders.all()) {
            Event event = events.get(order.eventId());
            boolean soon = event.start().isAfter(now) && event.start().isBefore(now.plus(Duration.ofHours(24)));
            if (order.status() == OrderStatus.PAID && soon && !event.cancelled() && remindedOrders.add(order.id())) {
                mailer.send(template.compose(event, users.get(order.userId())));
            }
        }
    }
}
