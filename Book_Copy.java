public class Book_Copy {

    
    public enum Status {
        AVAILABLE,
        RESERVED,
        PENDING_APPROVAL,
        LOANED
    }

    private String copyID;       
    private Book book;           
    private Status status;
    private Shelf shelf;         
    private String barcodeNumber;

    public Book_Copy(String copyID, Book book, Shelf shelf, String barcodeNumber) {
        this.copyID        = copyID;
        this.book          = book;
        this.shelf         = shelf;
        this.barcodeNumber = barcodeNumber;
        this.status        = Status.AVAILABLE; // starts available
    }

    // --- State transitions (called by Librarian or Customer actions) ---

    // Customer triggers a reservation
    public void reserve() {
        if (status == Status.AVAILABLE) {
            status = Status.RESERVED;
        } else {
            System.out.println("Copy is not available for reservation.");
        }
    }

    // Customer submits loan request → goes to pending
    public void requestLoan() {
        if (status == Status.RESERVED) {
            status = Status.PENDING_APPROVAL;
        }
    }

    // Librarian approves the loan
    public void approveLoan() {
        if (status == Status.PENDING_APPROVAL) {
            status = Status.LOANED;
        }
    }

    // Librarian processes a return
    public void returnCopy() {
        if (status == Status.LOANED) {
            status = Status.AVAILABLE;
        }
    }

    public String getCopyID()        { return copyID; }
    public Book getBook()            { return book; }
    public Status getStatus()        { return status; }
    public Shelf getShelf()          { return shelf; }
    public void setShelf(Shelf shelf){ this.shelf = shelf; }
    public String getBarcodeNumber() { return barcodeNumber; }

    @Override
    public String toString() {
        return "Copy[" + copyID + "] of \"" + book.getTitle()
               + "\" - Status: " + status
               + " | Shelf: " + (shelf != null ? shelf.toString() : "Unassigned");
    }
}
