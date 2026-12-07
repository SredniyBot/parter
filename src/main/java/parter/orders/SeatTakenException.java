package parter.orders;

/** Хотя бы одно из выбранных мест уже занято. */
public class SeatTakenException extends RuntimeException {

    public SeatTakenException(String message) {
        super(message);
    }
}
