import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Reservation_Storage extends Storage {

    private static final String FILE = "reservations.txt";

    @Override
    protected String getFileName() { return FILE; }

    // FORMAT: reservationID|ISBN|customerID1,customerID2,customerID3
    public void save(HashMap<String, Reservation> reservations) {
        List<String> lines = new ArrayList<>();
        for (Reservation r : reservations.values()) {
            if (r.isEmpty()) continue;
            StringBuilder queue = new StringBuilder();
            for (customer c : r.getWaitingList()) {
                if (queue.length() > 0) queue.append(",");
                queue.append(c.getUserID());
            }
            String notifiedID = r.getNotifiedCustomer() != null ? 
                r.getNotifiedCustomer().getUserID() : "NONE";
            String deadline = r.getNotifiedDeadline() != null ? 
                r.getNotifiedDeadline().toString() : "NONE";
            lines.add(r.getReservationID() + "|" + r.getBook().getISBN() + "|"
                + notifiedID + "|" + deadline + "|"
                + (queue.length() > 0 ? queue.toString() : "NONE"));
        }
        writeLines(lines);
    }

    // needs books and customers already loaded
    public void load(HashMap<String, Reservation> reservations,
                 HashMap<String, Book> books,
                 HashMap<String, customer> customers) {
        for (String line : readLines()) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            Book book = books.get(p[1]);
            if (book == null) continue;
            Reservation r = new Reservation(p[0], book);
            // restore notified customer
            if (!p[2].equals("NONE")) {
                customer notified = customers.get(p[2]);
                if (notified != null) r.setNotifiedCustomer(notified);
            }
            // restore deadline
            if (!p[3].equals("NONE"))
                r.setNotifiedDeadline(java.time.LocalDate.parse(p[3]));
            // restore queue
            if (!p[4].equals("NONE")) {
                for (String customerID : p[4].split(",")) {
                    customer c = customers.get(customerID);
                    if (c != null) r.addToQueue(c);
                }
            }
            reservations.put(r.getReservationID(), r);
        }
    }
}