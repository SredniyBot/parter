package parter.orders;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import parter.events.Event;
import parter.events.EventCatalog;
import parter.events.PriceBook;
import parter.payments.BankClient;
import parter.payments.PaymentSession;
import parter.seats.Seat;
import parter.seats.SeatHolds;
import parter.tickets.TicketCategory;

/** Покупка: бронирует места, создаёт заказ и платёж в банке. */
public class OrderService {

    /** Сколько места держатся за неоплаченным заказом. */
    public static final Duration HOLD = Duration.ofMinutes(15);
    /** Сколько страница банка принимает оплату. */
    public static final Duration BANK_PAGE = Duration.ofMinutes(20);

    /** Что получает покупатель: номер заказа и адрес страницы банка. */
    public record Placed(long orderId, String payUrl) {
    }

    private final OrderStore orders;
    private final SeatHolds holds;
    private final EventCatalog events;
    private final PriceBook prices;
    private final BankClient bank;
    private final Clock clock;
    private final AtomicLong lastId;

    public OrderService(OrderStore orders, SeatHolds holds, EventCatalog events, PriceBook prices, BankClient bank,
                        Clock clock, long firstOrderId) {
        this.orders = orders;
        this.holds = holds;
        this.events = events;
        this.prices = prices;
        this.bank = bank;
        this.clock = clock;
        this.lastId = new AtomicLong(firstOrderId - 1);
    }

    public Placed placeOrder(long userId, int eventId, List<Seat> seats, TicketCategory category) {
        Event event = events.get(eventId);
        if (event.cancelled()) {
            throw new IllegalStateException("событие " + eventId + " отменено");
        }
        long total = 0;
        for (Seat seat : seats) {
            if (!event.venue().hasSeat(seat)) {
                throw new IllegalArgumentException("в зале нет места " + seat);
            }
            total += prices.price(eventId, event.venue().zoneOf(seat));
        }
        long id = lastId.incrementAndGet();
        if (!holds.hold(eventId, seats, id)) {
            throw new SeatTakenException("место уже занято");
        }
        PaymentSession session;
        try {
            session = bank.createPayment(id, total, BANK_PAGE);
        } catch (RuntimeException e) {
            holds.release(id);
            throw e;
        }
        Instant now = clock.instant();
        orders.save(new Order(id, userId, eventId, List.copyOf(seats), category, total, OrderStatus.AWAITING_PAYMENT,
                now, now.plus(HOLD), session.paymentId()));
        return new Placed(id, session.pageUrl());
    }
}
