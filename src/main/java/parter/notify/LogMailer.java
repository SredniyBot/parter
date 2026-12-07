package parter.notify;

import java.util.ArrayList;
import java.util.List;

import parter.util.Log;

/** Письма никуда не уходят: записываются в журнал. Так работает стенд и тесты. */
public class LogMailer implements Mailer {

    private final List<Mail> sent = new ArrayList<>();

    @Override
    public synchronized void send(Mail mail) {
        sent.add(mail);
        Log.info("mail", "(не отправлено) " + mail.to() + ": " + mail.subject());
    }

    public synchronized List<Mail> sent() {
        return new ArrayList<>(sent);
    }
}
