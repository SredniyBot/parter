package parter.tickets;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import parter.seats.Seat;

/**
 * Хранилище билетов: файл, строка на билет, поля вида «имя=значение» через точку с запятой.
 * Строки только дописываются.
 */
public class TicketStore {

    private final Path file;

    public TicketStore(Path file) {
        this.file = file;
    }

    public synchronized void append(Ticket ticket) {
        String line = "id=" + ticket.id() + ";order=" + ticket.orderId() + ";event=" + ticket.eventId()
                + ";row=" + ticket.seat().row() + ";seat=" + ticket.seat().number() + ";price=" + ticket.price()
                + ";code=" + ticket.code() + ";category=" + ticket.category() + "\n";
        try {
            Files.writeString(file, line, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public synchronized List<Ticket> all() {
        if (!Files.exists(file)) {
            return List.of();
        }
        List<Ticket> tickets = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (!line.isBlank()) {
                    tickets.add(parse(line));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return tickets;
    }

    public List<Ticket> byOrder(long orderId) {
        return all().stream().filter(ticket -> ticket.orderId() == orderId).toList();
    }

    public List<Ticket> byEvent(int eventId) {
        return all().stream().filter(ticket -> ticket.eventId() == eventId).toList();
    }

    public long nextId() {
        return all().stream().mapToLong(Ticket::id).max().orElse(90_000) + 1;
    }

    static Ticket parse(String line) {
        Map<String, String> fields = new HashMap<>();
        for (String field : line.split(";")) {
            String[] pair = field.split("=", 2);
            fields.put(pair[0], pair[1]);
        }
        String category = fields.get("category");
        return new Ticket(Long.parseLong(fields.get("id")), Long.parseLong(fields.get("order")),
                Integer.parseInt(fields.get("event")),
                new Seat(Integer.parseInt(fields.get("row")), Integer.parseInt(fields.get("seat"))),
                Long.parseLong(fields.get("price")),
                category == null ? null : TicketCategory.valueOf(category),
                fields.get("code"));
    }
}
