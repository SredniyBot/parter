package parter.users;

import java.util.HashMap;
import java.util.Map;

/** Покупатели по номерам. */
public class Users {

    private final Map<Long, User> users = new HashMap<>();

    public synchronized void put(User user) {
        users.put(user.id(), user);
    }

    public synchronized User get(long id) {
        User user = users.get(id);
        if (user == null) {
            throw new IllegalArgumentException("нет покупателя " + id);
        }
        return user;
    }
}
