import java.util.HashMap;

public class LibraryDatabase {

    // --- HashMaps ---
    private static HashMap<String, Book>      books   = new HashMap<>();
    private static HashMap<String, Book_Copy> copies  = new HashMap<>();
    private static HashMap<String, Room>      rooms   = new HashMap<>();
    private static HashMap<String, Shelf>     shelves = new HashMap<>();
    private static HashMap<String, loan>      loans   = new HashMap<>();
    private static HashMap<String, Reservation> reservations = new HashMap<>();

    // --- Storage instances ---
    private static Book_Storage     bookStorage  = new Book_Storage();
    private static Book_Copy_Storage copyStorage  = new Book_Copy_Storage();
    private static Room_Storage     roomStorage  = new Room_Storage();
    private static Shelf_Storage    shelfStorage = new Shelf_Storage();
    private static Loan_Storage     loanStorage  = new Loan_Storage();
    private static Reservation_Storage reservationStorage = new Reservation_Storage();


    // --- LOAD ---
    public static void loadAll() {
        for (Room r      : roomStorage.load())
            rooms.put(r.getRoomID(), r);
        for (Shelf s     : shelfStorage.load(rooms))
            shelves.put(s.getShelfID(), s);
        for (Book b      : bookStorage.load())
            books.put(b.getISBN(), b);
        for (Book_Copy c : copyStorage.load(books, shelves)) {
            copies.put(c.getCopyID(), c);
            // restore librarian lists
            if (c.getStatus() == Book_Copy.Status.PENDING_APPROVAL)
                librarian.getPendingApprovalList().add(c);
            else if (c.getStatus() == Book_Copy.Status.LOANED)
                librarian.getLoanedBookList().add(c);

            if (c.getPendingBorrowerID() != null) {
                customer borrower = UserDatabase.getAllCustomers().get(c.getPendingBorrowerID());
                if (borrower != null) c.setPendingBorrower(borrower);
                    c.setPendingBorrowerID(null); // clear temp field
            }
        }
        for (loan l      : loanStorage.load(copies, UserDatabase.getAllCustomers()))
            loans.put(l.getLoanID(), l);
        reservationStorage.load(reservations, books, UserDatabase.getAllCustomers());
        System.out.println("Library loaded:");
        System.out.println(books.size()   + " books | " +
                           copies.size()  + " copies | " +
                           rooms.size()   + " rooms | " +
                           shelves.size() + " shelves | " +
                           loans.size()   + " loans");
    }

    // --- SAVE ---
    public static void saveAll() {
        bookStorage.save(books.values().stream().toList());
        copyStorage.save(copies.values().stream().toList());
        roomStorage.save(rooms.values().stream().toList());
        shelfStorage.save(shelves.values().stream().toList());
        loanStorage.save(loans.values().stream().toList());
        reservationStorage.save(reservations);

        System.out.println("Library saved successfully.");
    }

    // --- QUICK LOOKUPS ---
    public static Book      getBook(String ISBN)     { return books.get(ISBN); }
    public static Book_Copy getCopy(String copyID)   { return copies.get(copyID); }
    public static Room      getRoom(String roomID)   { return rooms.get(roomID); }
    public static Shelf     getShelf(String shelfID) { return shelves.get(shelfID); }
    public static loan      getLoan(String loanID)   { return loans.get(loanID); }

    // --- ADD ---
    public static void addBook(Book b)      { books.put(b.getISBN(), b); }
    public static void addCopy(Book_Copy c) { copies.put(c.getCopyID(), c); }
    public static void addRoom(Room r)      { rooms.put(r.getRoomID(), r); }
    public static void addShelf(Shelf s)    { shelves.put(s.getShelfID(), s); }
    public static void addLoan(loan l)      { loans.put(l.getLoanID(), l); }
    public static void addReservation(Reservation r)      { reservations.put(r.getReservationID(), r); }

    // --- REMOVE ---
    public static void removeBook(String ISBN)     { books.remove(ISBN); }
    public static void removeCopy(String copyID)   { copies.remove(copyID); }
    public static void removeRoom(String roomID)   { rooms.remove(roomID); }
    public static void removeShelf(String shelfID) { shelves.remove(shelfID); }
    public static void removeLoan(String loanID)   { loans.remove(loanID); }
    public static void removeReservation(String reservationID) { reservations.remove(reservationID); }

    // --- GETTERS FOR FULL MAPS ---
    public static HashMap<String, Book>      getAllBooks()   { return books; }
    public static HashMap<String, Book_Copy> getAllCopies()  { return copies; }
    public static HashMap<String, Room>      getAllRooms()   { return rooms; }
    public static HashMap<String, Shelf>     getAllShelves() { return shelves; }
    public static HashMap<String, loan>      getAllLoans()   { return loans; }
    public static HashMap<String, Reservation> getAllReservations() { return reservations; }

    // duplicate controls
    public static String generateCopyID() {
        int max = 0;
        for (String id : copies.keySet()) {
            try {
                int num = Integer.parseInt(id.substring(2)); // strip "CP"
                if (num > max) max = num;
            } catch (NumberFormatException e) {}
        }
        return "CP" + (max + 1);
    }   


    public static String generateBarcode() {
        int max = 0;
        for (Book_Copy c : copies.values()) {
            try {
                int num = Integer.parseInt(c.getBarcodeNumber().substring(3)); // strip "BAR"
                if (num > max) max = num;
            } catch (NumberFormatException e) {}
        }
        return "BAR" + String.format("%03d", max + 1); // BAR001, BAR002 etc.
    }
    public static String generateLoanID() {
        int max = 0;
        for (String id : loans.keySet()) {
            try {
                int num = Integer.parseInt(id.substring(2)); // strip "LN"
                if (num > max) max = num;
            } catch (NumberFormatException e) {}
        }
        return "LN" + (max + 1);
    } 

    public static String generateReservationID() {
            int max = 0;
            for (String id : reservations.keySet()) {
                try {
                    int num = Integer.parseInt(id.substring(1)); // strip "R"
                    if (num > max) max = num;
                } catch (NumberFormatException e) {}
            }
            return "R" + (max + 1);
        }

    public static boolean bookExists(String ISBN) {
        return books.containsKey(ISBN);
    }
    public static boolean roomExists(String roomID) {
        return rooms.containsKey(roomID);
    }
    public static boolean shelfExists(String shelfID) {
        return shelves.containsKey(shelfID);
    }

    public static Reservation getReservationByISBN(String ISBN) {
        for (Reservation r : reservations.values())
            if (r.getBook().getISBN().equals(ISBN)) return r;
        return null;
    }
    public static void checkOverdueLoans() {
        for (loan l : loans.values()) {
            if (l.isOverdue() && !l.isReturned()) {
                customer borrower = l.getBorrower();
                if (!borrower.isHasRestriction()) {
                    borrower.setHasRestriction(true);
                    System.out.println("Customer " + borrower.getName() 
                        + " restricted due to overdue loan: " + l.getLoanID());
                }
            }
        }
    }
    public static void checkReservationDeadlines() {
        for (Reservation r : reservations.values())
            r.checkDeadline(); // no parameter
    }
        
}
