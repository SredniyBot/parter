package parter.notify;

/** Отправка писем. */
public interface Mailer {

    void send(Mail mail);
}
