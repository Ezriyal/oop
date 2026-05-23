import java.util.ArrayList;
import java.util.List;

public class customer extends user {

    private List<loan> activeLoans;
    private List<Book_Copy> reservations;
    private boolean hasRestriction;

    public customer(String userID, String name, String email,
                    String nationalID, String passwordHash) {
        super(userID, name, email, nationalID, passwordHash);
        this.activeLoans    = new ArrayList<>();
        this.reservations   = new ArrayList<>();
        this.hasRestriction = false;
    }

    // --- Actions ---
    public void reserveBook(String ISBN) {
        Book book = LibraryDatabase.getBook(ISBN);
        if (book == null) {
            System.out.println("Book not found.");
            return;
        }
        if (hasRestriction) {
            System.out.println("Account has an active restriction.");
            return;
        }
        Book_Copy copy = book.getAvailableCopy();
        if (copy == null) return;
        copy.reserve();
        reservations.add(copy);
        System.out.println(name + " reserved: " + book.getTitle());
    }

    public void requestLoan(Book_Copy copy) {
    if (reservations.contains(copy)) {
        copy.requestLoan();
        librarian.getPendingApprovalList().add(copy);
        System.out.println(name + " requested loan for: " + copy.getBook().getTitle());
    } else {
        System.out.println("You have not reserved this copy.");
    }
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
    public List<Book_Copy> getReservations()     { return reservations; }

    @Override
    public void showDashboard() {
        System.out.println("=== Customer Dashboard: " + name + " ===");
        System.out.println("Active loans: "  + activeLoans.size());
        System.out.println("Reservations: "  + reservations.size());
        System.out.println("Restriction: "   + (hasRestriction ? "Yes" : "No"));
    }
}
