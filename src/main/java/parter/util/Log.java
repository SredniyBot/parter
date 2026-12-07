package parter.util;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Журнал приложения: строка на событие, в стандартный вывод. */
public final class Log {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private Log() {
    }

    public static void info(String part, String message) {
        write("INFO", part, message);
    }

    public static void warn(String part, String message) {
        write("WARN", part, message);
    }

    private static void write(String level, String part, String message) {
        System.out.println(LocalTime.now().format(TIME) + " " + level + " [" + part + "] " + message);
    }
}
