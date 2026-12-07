package parter.notify;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import parter.events.Event;
import parter.testing.TestApp;
import parter.users.User;

class ReminderMailTest {

    @Test
    void reminderShowsWhenTheEventStarts() {
        TestApp test = new TestApp();
        Event event = test.app.events().get(TestApp.EVENT);        // Москва, 20 ноября, 19:00

        Mail mail = new ReminderMail().compose(event, new User(1, "Анна", "anna@example.com"));

        assertEquals("anna@example.com", mail.to());
        assertTrue(mail.text().contains("20 ноября, 19:00"), mail.text());
    }
}
