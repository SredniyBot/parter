package parter.testing;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import parter.payments.BankClient;
import parter.payments.BankOperation;
import parter.payments.PaymentSession;
import parter.payments.StatementPage;

/** Банк для тестов: отвечает сразу, помнит созданные платежи и возвраты. */
public class FakeBank implements BankClient {

    public final List<Long> createdForOrders = new ArrayList<>();
    /** Возвраты: номер платежа и сумма в копейках. */
    public final Map<String, Long> refunds = new HashMap<>();
    /** Сколько операций банк отдаёт на одной странице выписки. По умолчанию вся выписка — одна страница. */
    public int pageSize = Integer.MAX_VALUE;
    private final List<BankOperation> statement = new ArrayList<>();

    @Override
    public PaymentSession createPayment(long orderId, long amount, Duration pageLifetime) {
        createdForOrders.add(orderId);
        return new PaymentSession("pay-" + orderId, "https://bank.example/pay/" + orderId);
    }

    @Override
    public void refund(String paymentId, long amount) {
        refunds.put(paymentId, amount);
    }

    @Override
    public StatementPage statement(String account, LocalDate day, int page) {
        int pages = Math.max(1, (int) Math.ceil(statement.size() / (double) pageSize));
        int from = (int) Math.min((long) (page - 1) * pageSize, statement.size());
        int to = (int) Math.min((long) from + pageSize, statement.size());
        return new StatementPage(new ArrayList<>(statement.subList(from, to)), page, pages);
    }

    /** Добавляет в выписку проведённый платёж. */
    public void addToStatement(long orderId, long amount) {
        statement.add(new BankOperation("pay-" + orderId, orderId, amount, Instant.parse("2026-11-10T10:00:00Z")));
    }
}
