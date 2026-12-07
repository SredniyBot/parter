package parter.payments;

/** Созданный платёж: номер в банке и адрес страницы, на которой покупатель платит. */
public record PaymentSession(String paymentId, String pageUrl) {
}
