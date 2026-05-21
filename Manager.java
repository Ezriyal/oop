import java.util.List;

public class Manager extends user {

    public Manager(String userID, String name, String email,
                   String nationalID, String passwordHash) {
        super(userID, name, email, nationalID, passwordHash);
    }

    public void addLibrarian(librarian l) {
        User_Storage.saveLibrarian(l);
        System.out.println("Librarian " + l.getName() + " added.");
    }

   public void removeLibrarian(String librarianID) {
    librarian.getAllLibrarians().removeIf(l -> l.getUserID().equals(librarianID));
    System.out.println("Librarian " + librarianID + " removed.");
}
    @Override
    public void showDashboard() {
        System.out.println("=== Manager Dashboard: " + name + " ===");
    }
}
