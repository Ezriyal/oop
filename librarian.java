import java.util.ArrayList;
import java.util.List;

public class librarian extends user 
{
    private static List<librarian> allLibrarians = new ArrayList<>();

    private static List<Book_Copy> pendingApprovalList = new ArrayList<>();
    private static List<Book_Copy> loanedBookList = new ArrayList<>();

    public librarian(String userID, String name, String email,
                    String nationalID, String passwordHash) {
        super(userID, name, email, nationalID, passwordHash);
    }

    public void addToPendingApproval(Book_Copy copy) {
        pendingApprovalList.add(copy);
    }

    public void approveLoan(Book_Copy copy) {
        if (copy.getStatus() == Book_Copy.Status.PENDING_APPROVAL) {
            copy.approveLoan();
            loanedBookList.add(copy);
            pendingApprovalList.remove(copy);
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

    // --- STATIC STORAGE ---
    public static void addLibrarian(librarian l)                { allLibrarians.add(l); }
    public static List<librarian> getAllLibrarians()             { return allLibrarians; }
    public static void setAllLibrarians(List<librarian> list)   { allLibrarians = list; }
    
    public static List<Book_Copy> getPendingApprovalList() { return pendingApprovalList; }
    public static List<Book_Copy> getLoanedBookList()      { return loanedBookList; }

    @Override
    public void showDashboard() {
        System.out.println("=== Librarian Dashboard: " + name + " ===");
        System.out.println("Pending approvals: " + pendingApprovalList.size());
        System.out.println("Currently loaned: " + loanedBookList.size());
    }  
}
