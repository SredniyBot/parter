package parter.payments;

import java.time.Instant;

/** Строка выписки банка: проведённый платёж. Сумма в копейках. */
public record BankOperation(String paymentId, long orderId, long amount, Instant time) {
}
