package parter.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Разбор и запись JSON без сторонних библиотек. Объект читается в Map, массив в List,
 * число в Long или Double.
 */
public final class Json {

    private final String text;
    private int position;

    private Json(String text) {
        this.text = text;
    }

    public static Object parse(String text) {
        Json json = new Json(text);
        Object value = json.value();
        json.skipSpaces();
        if (json.position != text.length()) {
            throw new IllegalArgumentException("лишний текст после JSON: " + text.substring(json.position));
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parseObject(String text) {
        return (Map<String, Object>) parse(text);
    }

    public static String quote(String value) {
        StringBuilder out = new StringBuilder("\"");
        for (char symbol : value.toCharArray()) {
            switch (symbol) {
                case '"' -> out.append("\\\"");
                case '\\' -> out.append("\\\\");
                case '\n' -> out.append("\\n");
                default -> out.append(symbol);
            }
        }
        return out.append('"').toString();
    }

    private Object value() {
        skipSpaces();
        char symbol = text.charAt(position);
        if (symbol == '{') {
            return object();
        }
        if (symbol == '[') {
            return array();
        }
        if (symbol == '"') {
            return string();
        }
        if (text.startsWith("true", position)) {
            position += 4;
            return Boolean.TRUE;
        }
        if (text.startsWith("false", position)) {
            position += 5;
            return Boolean.FALSE;
        }
        if (text.startsWith("null", position)) {
            position += 4;
            return null;
        }
        return number();
    }

    private Map<String, Object> object() {
        Map<String, Object> fields = new LinkedHashMap<>();
        position++;
        skipSpaces();
        while (text.charAt(position) != '}') {
            String name = string();
            skipSpaces();
            expect(':');
            fields.put(name, value());
            skipSpaces();
            if (text.charAt(position) == ',') {
                position++;
                skipSpaces();
            }
        }
        position++;
        return fields;
    }

    private List<Object> array() {
        List<Object> items = new ArrayList<>();
        position++;
        skipSpaces();
        while (text.charAt(position) != ']') {
            items.add(value());
            skipSpaces();
            if (text.charAt(position) == ',') {
                position++;
                skipSpaces();
            }
        }
        position++;
        return items;
    }

    private String string() {
        expect('"');
        StringBuilder out = new StringBuilder();
        while (text.charAt(position) != '"') {
            char symbol = text.charAt(position++);
            if (symbol == '\\') {
                char next = text.charAt(position++);
                out.append(next == 'n' ? '\n' : next);
            } else {
                out.append(symbol);
            }
        }
        position++;
        return out.toString();
    }

    private Number number() {
        int start = position;
        while (position < text.length() && "+-.eE0123456789".indexOf(text.charAt(position)) >= 0) {
            position++;
        }
        String number = text.substring(start, position);
        if (number.isEmpty()) {
            throw new IllegalArgumentException("не JSON: " + text.substring(start));
        }
        return number.contains(".") || number.contains("e") || number.contains("E")
                ? (Number) Double.valueOf(number) : (Number) Long.valueOf(number);
    }

    private void expect(char symbol) {
        if (text.charAt(position) != symbol) {
            throw new IllegalArgumentException("ожидался знак " + symbol + " в позиции " + position);
        }
        position++;
    }

    private void skipSpaces() {
        while (position < text.length() && Character.isWhitespace(text.charAt(position))) {
            position++;
        }
    }
}
