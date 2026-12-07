package parter.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;

/** Настройки окружения: файл вида «ключ=значение». У рабочей системы и у стенда файлы разные. */
public final class Settings {

    private final Properties values = new Properties();

    private Settings() {
    }

    public static Settings load(Path file) throws IOException {
        Settings settings = new Settings();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            settings.values.load(reader);
        }
        return settings;
    }

    public static Settings of(Map<String, String> values) {
        Settings settings = new Settings();
        settings.values.putAll(values);
        return settings;
    }

    public String get(String key, String byDefault) {
        return values.getProperty(key, byDefault);
    }

    public int getInt(String key, int byDefault) {
        return Integer.parseInt(get(key, String.valueOf(byDefault)));
    }

    public String require(String key) {
        String value = values.getProperty(key);
        if (value == null) {
            throw new IllegalStateException("в настройках нет ключа " + key);
        }
        return value;
    }
}
