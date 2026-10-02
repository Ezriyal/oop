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

    private customer pendingBorrower;
    private String pendingBorrowerID;


    public Book_Copy(String copyID, Book book, Shelf shelf, String barcodeNumber) {
        this.copyID        = copyID;
        this.book          = book;
        this.shelf         = shelf;
        this.barcodeNumber = barcodeNumber;
        this.status        = Status.AVAILABLE;
    }

    // --- State transitions ---
    public void reserve() {
        if (status == Status.AVAILABLE)
            status = Status.RESERVED;
        else
            System.out.println("Copy is not available for reservation.");
    }

    public void requestLoan() {
        if (status == Status.RESERVED)
            status = Status.PENDING_APPROVAL;
        else
            System.out.println("Copy is not reserved.");
    }

    public void approveLoan() {
        if (status == Status.PENDING_APPROVAL)
            status = Status.LOANED;
        else
            System.out.println("Copy is not pending approval.");
    }

    public void returnCopy() {
        if (status == Status.LOANED)
            status = Status.AVAILABLE;
        else
            System.out.println("Copy is not currently loaned.");
    }

    // --- Getters ---
    public String getCopyID()        { return copyID; }
    public Book getBook()            { return book; }
    public Status getStatus()        { return status; }
    public Shelf getShelf()          { return shelf; }
    public void setShelf(Shelf s)    { this.shelf = s; }
    public customer getPendingBorrower()          { return pendingBorrower; }
    public void setPendingBorrower(customer c)    { this.pendingBorrower = c; } 
    public String getPendingBorrowerID()         { return pendingBorrowerID; }
    public void setPendingBorrowerID(String id)  { this.pendingBorrowerID = id; }
    public String getBarcodeNumber() { return barcodeNumber; }

    @Override
    public String toString() {
        return "Copy[" + copyID + "] of \"" + book.getTitle()
               + "\" - Status: " + status
               + " | Shelf: " + (shelf != null ? shelf.toString() : "Unassigned");
    }
}
