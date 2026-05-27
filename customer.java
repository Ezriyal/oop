import java.util.ArrayList;
import java.util.List;

public class customer extends user {

    private List<loan> activeLoans;
    private boolean hasRestriction;

    public customer(String userID, String name, String email,
                    String nationalID, String passwordHash) {
        super(userID, name, email, nationalID, passwordHash);
        this.activeLoans    = new ArrayList<>();
        this.hasRestriction = false;
    }

    // --- Actions ---
   public void requestBook(String ISBN) {
        Book book = LibraryDatabase.getBook(ISBN);
        if (book == null) { System.out.println("Book not found."); return; }
        if (hasRestriction) { System.out.println("Account has an active restriction."); return; }

        Reservation res = LibraryDatabase.getReservationByISBN(ISBN);

        // if there is a reservation queue for this book
        if (res != null && !res.isEmpty()) {
            // only the notified customer can loan it
            if (res.getNotifiedCustomer() == this) {
                Book_Copy copy = book.getAvailableCopy();
                if (copy != null && res.claimBook(this, copy)) {
                    copy.setPendingBorrower(this);
                    copy.reserve();
                    copy.requestLoan();
                    librarian.getPendingApprovalList().add(copy);
                    System.out.println(name + " successfully claimed reserved book: " + book.getTitle());
                    if (res.isEmpty()) LibraryDatabase.removeReservation(res.getReservationID());
                }
            } else {
                // check if this customer is already in the queue
                if (res.getWaitingList().contains(this)) {
                    System.out.println("You are already in the queue for: " + book.getTitle());
                } else {
                    // join the queue
                    res.addToQueue(this);
                }
            }
            return;
        }

        Book_Copy copy = book.getAvailableCopy();
        if (copy != null) {
            // no reservation queue — free to loan
            copy.setPendingBorrower(this);
            copy.reserve();
            copy.requestLoan();
            librarian.getPendingApprovalList().add(copy);
            System.out.println(name + " requested loan for: " + book.getTitle());
        } else {
            // no copy available — join queue
            joinReservationQueue(book);
        }
    }

    private void joinReservationQueue(Book book) {
        Reservation res = LibraryDatabase.getReservationByISBN(book.getISBN());
        if (res == null) {
            String resID = LibraryDatabase.generateReservationID(); // use this
            res = new Reservation(resID, book);
            LibraryDatabase.addReservation(res);
        }
        res.addToQueue(this);
    }
    
    public void returnBook(Book_Copy copy) {
        if (activeLoans.removeIf(l -> l.getCopy() == copy)) {
            copy.returnCopy();
            librarian.getLoanedBookList().remove(copy);
            System.out.println(name + " returned: " + copy.getBook().getTitle());
        } else {
            System.out.println("This loan does not belong to you.");
        }
    }

    public void addLoan(loan l) {
        activeLoans.add(l);
    }

    // --- Search ---
    public void searchByTitle(String title) {
        boolean found = false;
        for (Book b : LibraryDatabase.getAllBooks().values()) {
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) System.out.println("No books found with title: " + title);
    }

    public void searchByAuthor(String author) {
        boolean found = false;
        for (Book b : LibraryDatabase.getAllBooks().values()) {
            if (b.getAuthor().toLowerCase().contains(author.toLowerCase())) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) System.out.println("No books found by author: " + author);
    }

    public void searchByGenre(Book.Genre genre) {
        boolean found = false;
        for (Book b : LibraryDatabase.getAllBooks().values()) {
            if (b.getGenre() == genre) {
                System.out.println(b);
                found = true;
            }
        }
        if (!found) System.out.println("No books found in genre: " + genre.name());
    }

    // --- Getters & Setters ---
    public boolean isHasRestriction()            { return hasRestriction; }
    public void setHasRestriction(boolean value) { this.hasRestriction = value; }
    public List<loan> getActiveLoans()           { return activeLoans; }

    @Override
    public void showDashboard() {
        System.out.println("=== Customer Dashboard: " + name + " ===");
        System.out.println("Active loans: "  + activeLoans.size());
        System.out.println("Restriction: "   + (hasRestriction ? "Yes" : "No"));

        // show reservation notifications
        boolean hasNotification = false;
        for (Reservation r : LibraryDatabase.getAllReservations().values()) {
            if (r.getNotifiedCustomer() == this) {
                System.out.println("*** BOOK AVAILABLE: \"" + r.getBook().getTitle() 
                    + "\" — loan it before " + r.getNotifiedDeadline() + "! ***");
                hasNotification = true;
            }
        }
        if (!hasNotification) System.out.println("No pending notifications.");
    }
}
