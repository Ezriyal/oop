public class Manager extends user {

    public Manager(String userID, String name, String email,
                   String nationalID, String passwordHash) {
        super(userID, name, email, nationalID, passwordHash);
    }

    // --- Librarian management ---
    public void addLibrarian(librarian l) {
        UserDatabase.addLibrarian(l);
        System.out.println("Librarian " + l.getName() + " added.");
    }

    public void removeLibrarian(String librarianID) {
        UserDatabase.removeLibrarian(librarianID);
        System.out.println("Librarian " + librarianID + " removed.");
    }

    // --- Customer management ---
    
    public void removeCustomer(String customerID) {
        UserDatabase.removeCustomer(customerID);
        System.out.println("Customer " + customerID + " removed.");
    }

    public void restrictCustomer(String customerID) {
        customer c = UserDatabase.getCustomer(customerID);
        if (c != null) {
            c.setHasRestriction(true);
            System.out.println("Customer " + c.getName() + " restricted.");
        } else {
            System.out.println("Customer not found.");
        }
    }

    public void liftRestriction(String customerID) {
        customer c = UserDatabase.getCustomer(customerID);
        if (c != null) {
            c.setHasRestriction(false);
            System.out.println("Restriction lifted for " + c.getName());
        } else {
            System.out.println("Customer not found.");
        }
    }

    // --- Library structure management ---
    public void addRoom(Room r) {
        LibraryDatabase.addRoom(r);
        System.out.println("Room " + r.getRoomID() + " added.");
    }

    public void removeRoom(String roomID) {
        LibraryDatabase.removeRoom(roomID);
        System.out.println("Room " + roomID + " removed.");
    }

    public void addShelf(Shelf s) {
        LibraryDatabase.addShelf(s);
        System.out.println("Shelf " + s.getShelfID() + " added.");
    }

    public void removeShelf(String shelfID) {
        LibraryDatabase.removeShelf(shelfID);
        System.out.println("Shelf " + shelfID + " removed.");
    }

    @Override
    public void showDashboard() {
        System.out.println("=== Manager Dashboard: " + name + " ===");
        System.out.println("Customers: "  + UserDatabase.getAllCustomers().size());
        System.out.println("Librarians: " + UserDatabase.getAllLibrarians().size());
        System.out.println("Rooms: "      + LibraryDatabase.getAllRooms().size());
        System.out.println("Shelves: "    + LibraryDatabase.getAllShelves().size());
    }
}
