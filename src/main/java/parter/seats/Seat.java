package parter.seats;

/** Место в зале: ряд и номер в ряду, оба с единицы. */
public record Seat(int row, int number) {

    /** Читает место из записи вида «7-14». */
    public static Seat parse(String text) {
        String[] parts = text.trim().split("-");
        return new Seat(Integer.parseInt(parts[0]), Integer.parseInt(parts[1]));
    }

    @Override
    public String toString() {
        return row + "-" + number;
    }
}
