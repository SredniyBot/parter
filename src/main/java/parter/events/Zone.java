package parter.events;

/** Ценовая зона зала: название и ряды, которые в неё входят. */
public record Zone(String name, int firstRow, int lastRow) {

    public boolean contains(int row) {
        return row >= firstRow && row <= lastRow;
    }
}
