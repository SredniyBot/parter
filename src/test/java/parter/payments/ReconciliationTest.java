package parter.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import parter.testing.FakeBank;

class ReconciliationTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 10);

    private static int confirm(int operations, ConfirmedPayments confirmed) {
        FakeBank bank = new FakeBank();
        for (int orderId = 1; orderId <= operations; orderId++) {
            bank.addToStatement(orderId, 1_500_00);
        }
        return new Reconciliation(bank, confirmed).confirm("partner-1", DAY);
    }

    @Test
    void everyOperationOfTheStatementIsConfirmed() {
        ConfirmedPayments confirmed = new ConfirmedPayments();

        assertEquals(3, confirm(3, confirmed));
        assertTrue(confirmed.contains(1) && confirmed.contains(2) && confirmed.contains(3));
    }

    @Test
    void busyDayIsConfirmedToo() {
        ConfirmedPayments confirmed = new ConfirmedPayments();

        assertEquals(12, confirm(12, confirmed));
        assertEquals(12, confirmed.count());
    }
}
