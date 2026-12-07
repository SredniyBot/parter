package parter.events;

import java.time.ZoneId;
import java.util.List;

import parter.seats.Seat;

/** Площадка: город, часовой пояс, размер зала и ценовые зоны. */
public record Venue(int id, String name, String city, ZoneId zone, int rows, int seatsPerRow, List<Zone> zones) {

    public boolean hasSeat(Seat seat) {
        return seat.row() >= 1 && seat.row() <= rows && seat.number() >= 1 && seat.number() <= seatsPerRow;
    }

    public String zoneOf(Seat seat) {
        for (Zone priceZone : zones) {
            if (priceZone.contains(seat.row())) {
                return priceZone.name();
            }
        }
        throw new IllegalArgumentException("ряд " + seat.row() + " не входит ни в одну зону площадки " + name);
    }
}
