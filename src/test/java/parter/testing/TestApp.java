package parter.testing;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import parter.App;
import parter.config.Settings;
import parter.events.Event;
import parter.events.Venue;
import parter.events.Zone;
import parter.notify.LogMailer;
import parter.orders.OrderService;
import parter.seats.Seat;
import parter.tickets.TicketCategory;
import parter.users.User;

/**
 * Приложение, собранное для теста: банк, почта и часы подставные. В афише одно событие:
 * № 101 в московском клубе на 5 рядов по 8 мест, билет 1 500 ₽. Покупателей двое: Анна (1) и Борис (2).
 */
public class TestApp {

    public static final Venue CLUB = new Venue(1, "Клуб «Гараж»", "Москва", ZoneId.of("Europe/Moscow"), 5, 8,
            List.of(new Zone("Зал", 1, 5)));
    public static final int EVENT = 101;
    public static final long PRICE = 1_500_00;
    public static final long ANNA = 1;
    public static final long BORIS = 2;

    public final TestClock clock = new TestClock(Instant.parse("2026-11-10T09:00:00Z"));
    public final FakeBank bank = new FakeBank();
    public final LogMailer mailer = new LogMailer();
    public final Path ticketFile = newTicketFile();
    public final App app;

    public TestApp() {
        app = new App(Settings.of(Map.of()), bank, mailer, clock, ticketFile);
        app.events().put(new Event(EVENT, "Концерт", CLUB, Instant.parse("2026-11-20T16:00:00Z"), false));
        app.prices().publish(EVENT, Map.of("Зал", PRICE));
        app.users().put(new User(ANNA, "Анна", "anna@example.com"));
        app.users().put(new User(BORIS, "Борис", "boris@example.com"));
    }

    /** Покупатель выбирает места («2-3,2-4») и уходит на страницу банка. Возвращает номер заказа. */
    public long order(long userId, String seats) {
        List<Seat> list = Arrays.stream(seats.split(",")).map(Seat::parse).toList();
        OrderService.Placed placed = app.orderService().placeOrder(userId, EVENT, list, TicketCategory.ADULT);
        app.replication().run();
        return placed.orderId();
    }

    /** Банк сообщает, что заказ оплачен. */
    public void pay(long orderId) {
        long total = app.primary().find(orderId).orElseThrow().total();
        app.paymentCallback().paid(orderId, "pay-" + orderId, total);
        app.replication().run();
    }

    /** Заказ и оплата сразу. */
    public long buy(long userId, String seats) {
        long orderId = order(userId, seats);
        pay(orderId);
        return orderId;
    }

    public static Path newTicketFile() {
        try {
            Path file = Files.createTempFile("tickets", ".txt");
            Files.delete(file);
            file.toFile().deleteOnExit();
            return file;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
