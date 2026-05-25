import java.time.LocalDate;
import java.util.LinkedList;
import java.util.Queue;

public class Reservation {
    private String reservationID;
    private Book book;
    private Queue<customer> waitingList;
    private LocalDate createdDate;
    private customer notifiedCustomer; // who is currently notified
    private LocalDate notifiedDeadline; // their 2 day deadline

    public Reservation(String reservationID, Book book) {
        this.reservationID    = reservationID;
        this.book             = book;
        this.waitingList      = new LinkedList<>();
        this.createdDate      = LocalDate.now();
        this.notifiedCustomer = null;
        this.notifiedDeadline = null;
    }

    public void addToQueue(customer c) {
        if (waitingList.contains(c) || c == notifiedCustomer) {
            System.out.println(c.getName() + " is already in the queue for " + book.getTitle());
            return;
        }
        waitingList.add(c);
        System.out.println(c.getName() + " added to waiting list for \"" + book.getTitle()
            + "\" — position: " + (waitingList.size() + (notifiedCustomer != null ? 1 : 0)));
    }

    // call this when a copy becomes available
    public void notifyNext(Book_Copy copy) {
        if (notifiedCustomer != null) return; // someone already notified
        customer next = waitingList.poll();
        if (next == null) return;
        notifiedCustomer = next;
        notifiedDeadline = LocalDate.now().plusDays(2);
        System.out.println("\"" + book.getTitle() + "\" is now available for " 
            + next.getName() + "! You have until " + notifiedDeadline + " to loan it.");
    }

    // call this at startup to check if deadline passed
    public void checkDeadline(Book_Copy availableCopy) {
        if (notifiedCustomer == null) return;
        if (LocalDate.now().isAfter(notifiedDeadline)) {
            System.out.println(notifiedCustomer.getName() 
                + " missed their deadline for \"" + book.getTitle() + "\" — removed from queue.");
            notifiedCustomer = null;
            notifiedDeadline = null;
            // notify next person
            notifyNext(availableCopy);
        }
    }

    // called when notified customer manually loans the book
    public boolean claimBook(customer c, Book_Copy copy) {
        if (notifiedCustomer != c) {
            System.out.println("You are not next in queue for this book.");
            return false;
        }
        if (LocalDate.now().isAfter(notifiedDeadline)) {
            System.out.println("Your deadline has passed.");
            notifiedCustomer = null;
            notifiedDeadline = null;
            notifyNext(copy);
            return false;
        }
        // success — clear notification
        notifiedCustomer = null;
        notifiedDeadline = null;
        return true;
    }

    public boolean isEmpty()                  { return waitingList.isEmpty() && notifiedCustomer == null; }
    public int getQueueSize()                 { return waitingList.size() + (notifiedCustomer != null ? 1 : 0); }
    public Queue<customer> getWaitingList()   { return waitingList; }
    public customer getNotifiedCustomer()     { return notifiedCustomer; }
    public LocalDate getNotifiedDeadline()    { return notifiedDeadline; }
    public void setNotifiedCustomer(customer c)      { this.notifiedCustomer = c; }
    public void setNotifiedDeadline(LocalDate date)  { this.notifiedDeadline = date; }
    public String getReservationID()          { return reservationID; }
    public Book getBook()                     { return book; }
    public LocalDate getCreatedDate()         { return createdDate; }

    @Override
    public String toString() {
        return "Reservation for \"" + book.getTitle() + "\" | Queue: " + waitingList.size()
            + (notifiedCustomer != null ? " | Notified: " + notifiedCustomer.getName() 
            + " until " + notifiedDeadline : "");
    }
}