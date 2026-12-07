package parter.payments;

import java.time.Duration;
import java.time.LocalDate;

/** Банк. Покупатель платит на странице банка; об оплате банк сообщает уведомлением (PaymentCallback). */
public interface BankClient {

    /** Создаёт платёж и возвращает адрес страницы банка. pageLifetime — сколько эта страница принимает оплату. */
    PaymentSession createPayment(long orderId, long amount, Duration pageLifetime);

    void refund(String paymentId, long amount);

    /** Выписка по счёту площадки за день: платежи, которые банк провёл. Страницы нумеруются с единицы. */
    StatementPage statement(String account, LocalDate day, int page);
}
