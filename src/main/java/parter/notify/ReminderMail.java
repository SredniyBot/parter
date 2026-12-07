package parter.notify;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import parter.events.Event;
import parter.users.User;

/** Письмо-напоминание о событии: уходит покупателям за сутки до начала. */
public class ReminderMail {

    private static final DateTimeFormatter WHEN = DateTimeFormatter
            .ofPattern("d MMMM, HH:mm", Locale.forLanguageTag("ru"))
            .withZone(ZoneId.systemDefault());

    public Mail compose(Event event, User user) {
        String text = user.name() + ", напоминаем: «" + event.title() + "», " + WHEN.format(event.start())
                + ". " + event.venue().name() + ", " + event.venue().city() + ".";
        return new Mail(user.email(), "Завтра: " + event.title(), text);
    }
}
