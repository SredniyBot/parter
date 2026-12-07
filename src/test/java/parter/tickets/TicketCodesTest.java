package parter.tickets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import parter.seats.Seat;

class TicketCodesTest {

    @Test
    void codeHasOnlyDigits() {
        assertTrue(TicketCodes.codeFor(101, new Seat(3, 7)).matches("\\d+"));
    }

    @Test
    void codeStartsWithEventNumber() {
        assertTrue(TicketCodes.codeFor(101, new Seat(3, 7)).startsWith("101"));
    }

    @Test
    void seatsOfTheHallGetDifferentCodes() {
        Set<String> codes = new HashSet<>();
        for (int row = 1; row <= 5; row++) {
            for (int number = 1; number <= 8; number++) {
                codes.add(TicketCodes.codeFor(101, new Seat(row, number)));
            }
        }
        assertEquals(40, codes.size());
    }
}
