package parter.partners;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import parter.util.Log;

/**
 * Загрузка цен из файла площадки. Строка файла: «зона;цена в рублях», например «Партер;2500».
 * Результат — цена в копейках по каждой зоне.
 */
public class PriceImport {

    public Map<String, Long> read(List<String> lines) {
        Map<String, Long> prices = new LinkedHashMap<>();
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            String[] parts = line.split(";");
            if (parts.length != 2) {
                throw new IllegalArgumentException("в строке должно быть два поля: " + line);
            }
            prices.put(parts[0].trim(), parsePrice(parts[1]));
        }
        Log.info("prices", "строк " + prices.size() + ", ошибок 0");
        return prices;
    }

    long parsePrice(String text) {
        try {
            Number rubles = NumberFormat.getInstance().parse(text.trim());
            return Math.round(rubles.doubleValue() * 100);
        } catch (ParseException e) {
            throw new IllegalArgumentException("цена не число: " + text);
        }
    }
}
