package parter.partners;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import parter.testing.TestApp;

class AgentReportTest {

    private static final LocalDate DAY = LocalDate.of(2026, 11, 10);

    @Test
    void salesShowEveryPaidOrder() {
        TestApp test = new TestApp();
        test.buy(TestApp.ANNA, "2-3");
        test.buy(TestApp.BORIS, "2-4,2-5");

        assertEquals(3 * TestApp.PRICE, test.app.salesReport().total(TestApp.CLUB.id(), DAY));
    }

    @Test
    void agentReportHasOnlyOrdersConfirmedByTheBank() {
        TestApp test = new TestApp();
        long first = test.buy(TestApp.ANNA, "2-3");
        test.buy(TestApp.BORIS, "2-4,2-5");
        test.bank.addToStatement(first, TestApp.PRICE);

        test.app.reconciliation().confirm("partner-1", DAY);

        assertEquals(TestApp.PRICE, test.app.agentReport().total(TestApp.CLUB.id(), DAY));
    }
}
