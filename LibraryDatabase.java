import java.util.HashMap;

public class LibraryDatabase {

    // --- HashMaps ---
    private static HashMap<String, Book>      books   = new HashMap<>();
    private static HashMap<String, Book_Copy> copies  = new HashMap<>();
    private static HashMap<String, Room>      rooms   = new HashMap<>();
    private static HashMap<String, Shelf>     shelves = new HashMap<>();
    private static HashMap<String, loan>      loans   = new HashMap<>();

    // --- Storage instances ---
    private static Book_Storage     bookStorage  = new Book_Storage();
    private static Book_Copy_Storage copyStorage  = new Book_Copy_Storage();
    private static Room_Storage     roomStorage  = new Room_Storage();
    private static Shelf_Storage    shelfStorage = new Shelf_Storage();
    private static Loan_Storage     loanStorage  = new Loan_Storage();

    // --- LOAD ---
    public static void loadAll() {
        for (Room r      : roomStorage.load())
            rooms.put(r.getRoomID(), r);
        for (Shelf s     : shelfStorage.load(rooms))
            shelves.put(s.getShelfID(), s);
        for (Book b      : bookStorage.load())
            books.put(b.getISBN(), b);
        for (Book_Copy c : copyStorage.load(books, shelves))
            copies.put(c.getCopyID(), c);
        for (loan l      : loanStorage.load(copies, UserDatabase.getAllCustomers()))
            loans.put(l.getLoanID(), l);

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

    // --- REMOVE ---
    public static void removeBook(String ISBN)     { books.remove(ISBN); }
    public static void removeCopy(String copyID)   { copies.remove(copyID); }
    public static void removeRoom(String roomID)   { rooms.remove(roomID); }
    public static void removeShelf(String shelfID) { shelves.remove(shelfID); }
    public static void removeLoan(String loanID)   { loans.remove(loanID); }

    // --- GETTERS FOR FULL MAPS ---
    public static HashMap<String, Book>      getAllBooks()   { return books; }
    public static HashMap<String, Book_Copy> getAllCopies()  { return copies; }
    public static HashMap<String, Room>      getAllRooms()   { return rooms; }
    public static HashMap<String, Shelf>     getAllShelves() { return shelves; }
    public static HashMap<String, loan>      getAllLoans()   { return loans; }
}