package parter.orders;

import java.time.Clock;
import java.time.Instant;

import parter.seats.SeatHolds;
import parter.util.Log;

/** Раз в минуту отменяет неоплаченные заказы с истёкшей бронью и возвращает их места в продажу. */
public class HoldExpiryJob implements Runnable {

    private final OrderStore orders;
    private final SeatHolds holds;
    private final Clock clock;

    public HoldExpiryJob(OrderStore orders, SeatHolds holds, Clock clock) {
        this.orders = orders;
        this.holds = holds;
        this.clock = clock;
    }

    @Override
    public void run() {
        Instant now = clock.instant();
        for (Order order : orders.all()) {
            if (order.status() == OrderStatus.AWAITING_PAYMENT && order.holdUntil().isBefore(now)) {
                orders.save(order.with(OrderStatus.CANCELLED));
                holds.release(order.id());
                Log.info("holds", "заказ " + order.id() + " отменён: бронь истекла");
            }
        }
    }
}
