package parter.seats;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Кто держит и кто купил каждое место. Бронь принадлежит заказу. Когда бронь истекает,
 * решает HoldExpiryJob: здесь сроков нет.
 */
public class SeatHolds {

    private record Place(int eventId, Seat seat) {
    }

    private final Map<Place, Long> heldBy = new HashMap<>();
    private final Map<Place, Long> soldTo = new HashMap<>();

    /** Бронирует все места за заказом. false — хотя бы одно из них занято, тогда не бронируется ни одно. */
    public synchronized boolean hold(int eventId, List<Seat> seats, long orderId) {
        for (Seat seat : seats) {
            if (!isFree(eventId, seat)) {
                return false;
            }
        }
        for (Seat seat : seats) {
            heldBy.put(new Place(eventId, seat), orderId);
        }
        return true;
    }

    /** Снимает бронь заказа: места снова в продаже. */
    public synchronized void release(long orderId) {
        heldBy.values().removeIf(holder -> holder == orderId);
    }

    /** Места оплачены: бронь превращается в продажу. */
    public synchronized void sell(int eventId, List<Seat> seats, long orderId) {
        for (Seat seat : seats) {
            Place place = new Place(eventId, seat);
            heldBy.remove(place);
            soldTo.put(place, orderId);
        }
    }

    /** Билеты сданы: места снова в продаже. */
    public synchronized void giveBack(long orderId) {
        soldTo.values().removeIf(owner -> owner == orderId);
    }

    public synchronized boolean isFree(int eventId, Seat seat) {
        Place place = new Place(eventId, seat);
        return !heldBy.containsKey(place) && !soldTo.containsKey(place);
    }

    /** Номер заказа, который держит или купил место; null — место свободно. */
    public synchronized Long owner(int eventId, Seat seat) {
        Place place = new Place(eventId, seat);
        Long buyer = soldTo.get(place);
        return buyer != null ? buyer : heldBy.get(place);
    }
}
