import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Loan_Storage extends Storage {

    private static final String FILE = "loans.txt";

    @Override
    protected String getFileName() { return FILE; }

    public void save(List<loan> loans) {
    List<String> lines = new ArrayList<>();
        for (loan l : loans) {
            if (!l.isReturned()) // only save active loans
                lines.add(l.getLoanID() + "|" + l.getCopy().getCopyID() + "|"
                    + l.getBorrower().getUserID() + "|" + l.getLoanDate() + "|"
                    + l.getDueDate() + "|"
                    + (l.getReturnDate() != null ? l.getReturnDate() : "NONE") + "|"
                    + l.isReturned());
        }
        writeLines(lines);
    }

    public List<loan> load(HashMap<String, Book_Copy> copies,
                           HashMap<String, customer> customers) {
        List<loan> list = new ArrayList<>();
        for (String line : readLines()) {
            String[] p = line.split("\\|");
            if (p.length < 7) continue;
            Book_Copy copy    = copies.get(p[1]);
            customer borrower = customers.get(p[2]);
            if (copy == null || borrower == null) continue;
            LocalDate loanDate = LocalDate.parse(p[3]);
            LocalDate dueDate  = LocalDate.parse(p[4]);
            int loanDays = (int) ChronoUnit.DAYS.between(loanDate, dueDate);
            loan l = new loan(p[0], copy, borrower, loanDate, loanDays);
            if (Boolean.parseBoolean(p[6])) {
                l.completeLoan();
            } 
            else {
                borrower.addLoan(l);
            }
            list.add(l);
        }
        return list;
    }
}
