package parter.payments;

import java.time.LocalDate;

import parter.util.Log;

/**
 * Ночная сверка с банком. Берёт выписку по счёту площадки за день и отмечает заказы,
 * оплату которых банк подтвердил. В отчёт агента идут только подтверждённые заказы.
 */
public class Reconciliation {

    private final BankClient bank;
    private final ConfirmedPayments confirmed;

    public Reconciliation(BankClient bank, ConfirmedPayments confirmed) {
        this.bank = bank;
        this.confirmed = confirmed;
    }

    /** Возвращает число подтверждённых заказов. */
    public int confirm(String account, LocalDate day) {
        StatementPage statement = bank.statement(account, day, 1);
        for (BankOperation operation : statement.items()) {
            confirmed.add(operation.orderId());
        }
        Log.info("reconciliation", "счёт " + account + ", " + day + ": подтверждено " + statement.items().size());
        return statement.items().size();
    }
}
