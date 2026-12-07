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

/** Банк для тестов: отвечает сразу, помнит созданные платежи и возвраты, выписку отдаёт целиком. */
public class FakeBank implements BankClient {

    public final List<Long> createdForOrders = new ArrayList<>();
    public final Map<String, Long> refunds = new HashMap<>();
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
        return new StatementPage(new ArrayList<>(statement), 1, 1);
    }

    /** Добавляет в выписку проведённый платёж. */
    public void addToStatement(long orderId, long amount) {
        statement.add(new BankOperation("pay-" + orderId, orderId, amount, Instant.parse("2026-11-10T10:00:00Z")));
    }
}
