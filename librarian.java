import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class librarian extends user {

    private static List<Book_Copy> pendingApprovalList = new ArrayList<>();
    private static List<Book_Copy> loanedBookList      = new ArrayList<>();
    
    public enum PlacementMode {
        AUTOMATIC,
        //or
        MANUAL
    }
    private static PlacementMode placementMode = PlacementMode.AUTOMATIC;
    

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
        if (placementMode == PlacementMode.AUTOMATIC) {
            BookPlacement.placeCopy(copy);
            System.out.println("Copy " + copy.getCopyID() + " added and placed automatically.");
        } 
        else {
            System.out.println("Copy " + copy.getCopyID() + " added — place it manually.");
        }
    }
    // --- Loan management ---
    public void addToPendingApproval(Book_Copy copy) {
        pendingApprovalList.add(copy);
    }

    public void approveLoan(Book_Copy copy) {
    if (copy.getStatus() == Book_Copy.Status.PENDING_APPROVAL) {
        customer borrower = copy.getPendingBorrower();
        if (borrower == null) {
            System.out.println("Could not find borrower for this copy.");
            return;
        }
        copy.approveLoan();
        copy.setPendingBorrower(null); // clear it
        loanedBookList.add(copy);
        pendingApprovalList.remove(copy);

        String loanID = LibraryDatabase.generateLoanID();
        loan l = new loan(loanID, copy, borrower, LocalDate.now(), 14);
        borrower.addLoan(l);
        LibraryDatabase.addLoan(l);
        System.out.println("Loan created: " + loanID + " for " + borrower.getName());
    } else {
        System.out.println("Copy is not pending approval.");
    }
}

    public void processReturn(Book_Copy copy) {
        if (copy.getStatus() == Book_Copy.Status.LOANED) {
            loan activeLoan = null;
            for (loan l : LibraryDatabase.getAllLoans().values()) {
                if (l.getCopy() == copy && !l.isReturned()) {
                    activeLoan = l;
                    break;
                }
            }

            if (activeLoan != null) {
                customer borrower = activeLoan.getBorrower();
                copy.returnCopy();
                activeLoan.completeLoan();
                LibraryDatabase.removeLoan(activeLoan.getLoanID());
                loanedBookList.remove(copy);
                borrower.getActiveLoans().remove(activeLoan);

                // lift restriction if no more overdue loans
                if (borrower.isHasRestriction() && !hasAnyOverdueLoans(borrower)) {
                    borrower.setHasRestriction(false);
                    System.out.println("Restriction lifted for " + borrower.getName());
                }
                
                // check reservation queue
                Reservation res = LibraryDatabase.getReservationByISBN(copy.getBook().getISBN());
                    if (res != null && !res.isEmpty()) {
                        res.notifyNext(); // no parameter needed
                    }
                    if (res != null && res.isEmpty()) {
                        LibraryDatabase.removeReservation(res.getReservationID());
                    }
                System.out.println("Return processed for: " + copy.getBook().getTitle());
            }
        } else {
            System.out.println("Copy is not currently loaned.");
        }
    }

    private boolean hasAnyOverdueLoans(customer c) {
        for (loan l : LibraryDatabase.getAllLoans().values()) {
            if (l.getBorrower() == c && l.isOverdue() && !l.isReturned())
                return true;
        }
        return false;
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
    public static PlacementMode getPlacementMode()              { return placementMode; }

    // --- Setters ---
    public static void setPlacementMode(PlacementMode mode)     { placementMode = mode; }

    @Override
    public void showDashboard() {
        System.out.println("=== Librarian Dashboard: " + name + " ===");
        System.out.println("Pending approvals: " + pendingApprovalList.size());
        System.out.println("Currently loaned: "  + loanedBookList.size());
        System.out.println("Total books: "        + LibraryDatabase.getAllBooks().size());
        System.out.println("Placement mode: "     + placementMode.name());
    }
}
