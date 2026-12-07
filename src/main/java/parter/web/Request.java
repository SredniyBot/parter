package parter.web;

import java.util.Map;

/** Запрос. userId — покупатель из сессии; 0 — гость. */
public record Request(String method, String path, long userId, Map<String, String> params) {

    public static Request get(String path, long userId) {
        return new Request("GET", path, userId, Map.of());
    }

    public static Request post(String path, long userId, Map<String, String> params) {
        return new Request("POST", path, userId, params);
    }

    public String param(String name) {
        String value = params.get(name);
        if (value == null) {
            throw new IllegalArgumentException("нет параметра " + name);
        }
        return value;
    }

    /** Часть пути по номеру: у «/orders/53310/done» часть 1 — «53310». */
    public String segment(int index) {
        return path.substring(1).split("/")[index];
    }
}
