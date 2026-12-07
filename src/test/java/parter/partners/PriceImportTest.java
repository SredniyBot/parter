package parter.partners;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class PriceImportTest {

    @Test
    void pricesAreReadInKopecks() {
        Map<String, Long> prices = new PriceImport().read(List.of("Партер;2500", "Балкон;1200"));

        assertEquals(Map.of("Партер", 2_500_00L, "Балкон", 1_200_00L), prices);
    }

    @Test
    void lineWithoutPriceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new PriceImport().read(List.of("Партер")));
    }

    @Test
    void wordInsteadOfPriceIsRefused() {
        assertThrows(IllegalArgumentException.class, () -> new PriceImport().read(List.of("Партер;дорого")));
    }
}
