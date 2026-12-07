package parter.notify;

/** Письмо покупателю. */
public record Mail(String to, String subject, String text) {
}
