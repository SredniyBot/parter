package parter;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import parter.cache.ResponseCache;
import parter.config.Settings;
import parter.events.EventCatalog;
import parter.events.PriceBook;
import parter.notify.CancellationService;
import parter.notify.Mailer;
import parter.notify.Mailers;
import parter.notify.ReminderJob;
import parter.orders.HoldExpiryJob;
import parter.orders.OrderService;
import parter.orders.OrdersQuery;
import parter.orders.PaymentCallback;
import parter.orders.PrimaryOrderStore;
import parter.orders.RefundCalculator;
import parter.orders.RefundService;
import parter.orders.ReplicaOrderStore;
import parter.orders.Replication;
import parter.partners.AgentReport;
import parter.partners.PriceImport;
import parter.partners.SalesReport;
import parter.payments.BankClient;
import parter.payments.ConfirmedPayments;
import parter.payments.HttpBankClient;
import parter.payments.Reconciliation;
import parter.seats.SeatHolds;
import parter.tickets.TicketIssuer;
import parter.tickets.TicketStore;
import parter.users.Users;
import parter.web.BankNotifyHandler;
import parter.web.CatalogHandler;
import parter.web.Dispatcher;
import parter.web.HealthHandler;
import parter.web.MyOrdersHandler;
import parter.web.OrderDoneHandler;
import parter.web.PurchaseHandler;

/**
 * Сборка приложения: создаёт все части и связывает их между собой. Банк, почта, часы и файл билетов
 * приходят снаружи, поэтому в тестах приложение собирается с подставными банком, почтой и часами.
 */
public class App {

    private final EventCatalog events = new EventCatalog();
    private final PriceBook prices = new PriceBook();
    private final Users users = new Users();
    private final SeatHolds holds = new SeatHolds();
    private final PrimaryOrderStore primary = new PrimaryOrderStore();
    private final ReplicaOrderStore replica = new ReplicaOrderStore();
    private final Replication replication = new Replication(primary, replica);
    private final ConfirmedPayments confirmed = new ConfirmedPayments();
    private final PriceImport priceImport = new PriceImport();
    private final TicketStore tickets;
    private final OrderService orderService;
    private final OrdersQuery ordersQuery;
    private final PaymentCallback paymentCallback;
    private final HoldExpiryJob holdExpiryJob;
    private final RefundService refunds;
    private final ReminderJob reminderJob;
    private final CancellationService cancellation;
    private final Reconciliation reconciliation;
    private final SalesReport salesReport;
    private final AgentReport agentReport;
    private final Dispatcher dispatcher;
    private ScheduledExecutorService jobs;

    public App(Settings settings, BankClient bank, Mailer mailer, Clock clock, Path ticketFile) {
        tickets = new TicketStore(ticketFile);
        TicketIssuer issuer = new TicketIssuer(tickets, events, prices);
        orderService = new OrderService(primary, holds, events, prices, bank, clock,
                settings.getInt("orders.first-id", 1));
        ordersQuery = new OrdersQuery(replica);
        paymentCallback = new PaymentCallback(primary, holds, issuer, mailer, users);
        holdExpiryJob = new HoldExpiryJob(primary, holds, clock);
        refunds = new RefundService(primary, tickets, new RefundCalculator(), bank, holds);
        reminderJob = new ReminderJob(events, primary, users, mailer, clock);
        cancellation = new CancellationService(events, primary, users, mailer, bank);
        reconciliation = new Reconciliation(bank, confirmed);
        salesReport = new SalesReport(primary, events);
        agentReport = new AgentReport(salesReport, confirmed);

        dispatcher = new Dispatcher(new ResponseCache(clock, Duration.ofSeconds(30)));
        dispatcher.cached("GET", "/api/events", new CatalogHandler(events));
        dispatcher.cached("GET", "/api/my/orders", new MyOrdersHandler(ordersQuery, users));
        dispatcher.route("POST", "/api/orders", new PurchaseHandler(orderService));
        dispatcher.route("GET", "/orders/{id}/done", new OrderDoneHandler(ordersQuery));
        dispatcher.route("POST", "/bank/notify", new BankNotifyHandler(paymentCallback));
        dispatcher.route("GET", "/health", new HealthHandler());
    }

    /** Собирает приложение для работы: банк и почта настоящие, какие именно — решают настройки. */
    public static App fromSettings(Path settingsFile) throws IOException {
        Settings settings = Settings.load(settingsFile);
        BankClient bank = new HttpBankClient(settings.require("bank.url"), settings.require("bank.key"));
        return new App(settings, bank, Mailers.fromSettings(settings), Clock.systemUTC(),
                Path.of(settings.get("tickets.file", "data/tickets.txt")));
    }

    /** Запускает задачи по расписанию. В тестах не вызывается: тест запускает задачи сам, когда ему нужно. */
    public void start() {
        jobs = Executors.newScheduledThreadPool(2);
        jobs.scheduleWithFixedDelay(replication, 0, 200, TimeUnit.MILLISECONDS);
        jobs.scheduleWithFixedDelay(holdExpiryJob, 1, 1, TimeUnit.MINUTES);
        jobs.scheduleWithFixedDelay(reminderJob, 1, 60, TimeUnit.MINUTES);
    }

    public void stop() {
        if (jobs != null) {
            jobs.shutdownNow();
        }
        dispatcher.shutdown();
    }

    public EventCatalog events() {
        return events;
    }

    public PriceBook prices() {
        return prices;
    }

    public Users users() {
        return users;
    }

    public SeatHolds holds() {
        return holds;
    }

    public PrimaryOrderStore primary() {
        return primary;
    }

    public ReplicaOrderStore replica() {
        return replica;
    }

    public Replication replication() {
        return replication;
    }

    public TicketStore tickets() {
        return tickets;
    }

    public OrderService orderService() {
        return orderService;
    }

    public OrdersQuery ordersQuery() {
        return ordersQuery;
    }

    public PaymentCallback paymentCallback() {
        return paymentCallback;
    }

    public HoldExpiryJob holdExpiryJob() {
        return holdExpiryJob;
    }

    public RefundService refunds() {
        return refunds;
    }

    public ReminderJob reminderJob() {
        return reminderJob;
    }

    public CancellationService cancellation() {
        return cancellation;
    }

    public Reconciliation reconciliation() {
        return reconciliation;
    }

    public ConfirmedPayments confirmed() {
        return confirmed;
    }

    public PriceImport priceImport() {
        return priceImport;
    }

    public SalesReport salesReport() {
        return salesReport;
    }

    public AgentReport agentReport() {
        return agentReport;
    }

    public Dispatcher dispatcher() {
        return dispatcher;
    }
}
