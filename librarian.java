import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class librarian extends user {

    private static List<Book_Copy> pendingApprovalList = new ArrayList<>();
    private static List<Book_Copy> loanedBookList      = new ArrayList<>();

    public librarian(String userID, String name, String email,
                     String nationalID, String passwordHash) {
        super(userID, name, email, nationalID, passwordHash);
    }

    // --- Book management ---
    public void addBook(Book b) {
        LibraryDatabase.addBook(b);
        System.out.println("Book " + b.getTitle() + " added.");
    }

    public void removeBook(String ISBN) {
        LibraryDatabase.removeBook(ISBN);
        System.out.println("Book " + ISBN + " removed.");
    }

    public void addBookCopy(Book_Copy copy) {
        LibraryDatabase.addCopy(copy);
        BookPlacement.placeCopy(copy);
        System.out.println("Copy " + copy.getCopyID() + " added and placed.");
    }

    // --- Loan management ---
    public void addToPendingApproval(Book_Copy copy) {
        pendingApprovalList.add(copy);
    }

  public void approveLoan(Book_Copy copy) {
    if (copy.getStatus() == Book_Copy.Status.PENDING_APPROVAL) {
        copy.approveLoan();
        loanedBookList.add(copy);
        pendingApprovalList.remove(copy);

        // find which customer has this copy in their active loans
        customer borrower = null;
        for (customer c : UserDatabase.getAllCustomers().values()) {
            for (loan l : c.getActiveLoans()) {
                if (l.getCopy() == copy) {
                    borrower = c;
                    break;
                }
            }
            if (borrower != null) break;
        }

        // if not found in activeLoans, check reservations
        if (borrower == null) {
            for (customer c : UserDatabase.getAllCustomers().values()) {
                if (c.getReservations().contains(copy)) {
                    borrower = c;
                    break;
                }
            }
        }

        if (borrower != null) {
            borrower.getReservations().remove(copy); // remove here instead
            String loanID = "LN" + (LibraryDatabase.getAllLoans().size() + 1);
            loan l = new loan(loanID, copy, borrower, LocalDate.now(), 14);
            borrower.addLoan(l);
            LibraryDatabase.addLoan(l);
            System.out.println("Loan created: " + loanID + " for " + borrower.getName());
        } 
        else {
            System.out.println("Could not find borrower for this copy.");
        }

    } else {
        System.out.println("Copy is not pending approval.");
    }
}

    public void processReturn(Book_Copy copy) {
        if (copy.getStatus() == Book_Copy.Status.LOANED) {
            copy.returnCopy();
            loanedBookList.remove(copy);
        } else {
            System.out.println("Copy is not currently loaned.");
        }
    }

    public void restrictCustomer(String customerID) {
        customer c = UserDatabase.getCustomer(customerID);
        if (c != null) {
            c.setHasRestriction(true);
            System.out.println(c.getName() + " has been restricted.");
        } else {
            System.out.println("Customer not found.");
        }
    }

    // --- Getters ---
    public static List<Book_Copy> getPendingApprovalList() { return pendingApprovalList; }
    public static List<Book_Copy> getLoanedBookList()      { return loanedBookList; }

    @Override
    public void showDashboard() {
        System.out.println("=== Librarian Dashboard: " + name + " ===");
        System.out.println("Pending approvals: " + pendingApprovalList.size());
        System.out.println("Currently loaned: "  + loanedBookList.size());
        System.out.println("Total books: "        + LibraryDatabase.getAllBooks().size());
    }
}
