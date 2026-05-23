import java.time.LocalDate;

public class loan {
    private String loanID;
    private Book_Copy copy;
    private customer borrower;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private boolean isReturned;

    public loan(String loanID, Book_Copy copy, customer borrower, LocalDate loanDate, int loanDays) {
        this.loanID     = loanID;
        this.copy       = copy;
        this.borrower   = borrower;
        this.loanDate   = loanDate;
        this.dueDate    = loanDate.plusDays(loanDays);
        this.returnDate = null;
        this.isReturned = false;
    }

    public void completeLoan() {
        this.returnDate = LocalDate.now();
        this.isReturned = true;
    }

    public boolean isOverdue() {
        if (isReturned) return false;
        return LocalDate.now().isAfter(dueDate);
    }

    public long getDaysOverdue() {
        if (!isOverdue()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    // Getters
    public String getLoanID()       { return loanID; }
    public Book_Copy getCopy()      { return copy; }
    public customer getBorrower()   { return borrower; }
    public LocalDate getLoanDate()  { return loanDate; }
    public LocalDate getDueDate()   { return dueDate; }
    public LocalDate getReturnDate(){ return returnDate; }
    public boolean isReturned()     { return isReturned; }

    @Override
    public String toString() {
        return "Loan[" + loanID + "] - " + copy.getBook().getTitle()
               + " | Borrower: " + borrower.getName()
               + " | Due: " + dueDate
               + (isReturned ? " | Returned: " + returnDate : "")
               + (isOverdue() ? " | OVERDUE by " + getDaysOverdue() + " days" : "");
    }
}
