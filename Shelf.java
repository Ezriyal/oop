import java.util.ArrayList;
import java.util.List;

public class Shelf {
    private String shelfID;
    private Book.Genre category;
    private Room room;
    private int rowCount;
    private int capacityPerRow;
    private List<List<Book_Copy>> rows;

    private static List<Shelf> allShelves = new ArrayList<>();

    public Shelf(String shelfID, Book.Genre category, Room room, int rowCount, int capacityPerRow) {
        this.shelfID        = shelfID;
        this.category       = category;
        this.room           = room;
        this.rowCount       = rowCount;
        this.capacityPerRow = capacityPerRow;
        this.rows           = new ArrayList<>();
        for (int i = 0; i < rowCount; i++)
            rows.add(new ArrayList<>());
    }

    // --- Static list methods ---
    public static void addShelf(Shelf s)                { allShelves.add(s); }
    public static List<Shelf> getAllShelves()            { return allShelves; }
    public static void setAllShelves(List<Shelf> list)  { allShelves = list; }

    public static Shelf findByID(String shelfID) {
        for (Shelf s : allShelves)
            if (s.getShelfID().equals(shelfID)) return s;
        return null;
    }

    public static Shelf findByCategory(Book.Genre category) {
        for (Shelf s : allShelves)
            if (s.getCategory() == category) return s;
        return null;
    }

    // --- Copy management ---
    public boolean addCopy(Book_Copy copy) {
        for (List<Book_Copy> row : rows) {
            if (row.size() < capacityPerRow) {
                row.add(copy);
                copy.setShelf(this);
                return true;
            }
        }
        System.out.println("Shelf " + shelfID + " is full.");
        return false;
    }

    public void removeCopy(Book_Copy copy) {
        for (List<Book_Copy> row : rows)
            row.remove(copy);
    }

    public boolean isFull() {
        for (List<Book_Copy> row : rows)
            if (row.size() < capacityPerRow) return false;
        return true;
    }

    public int getFreeSpace() {
        int free = 0;
        for (List<Book_Copy> row : rows)
            free += capacityPerRow - row.size();
        return free;
    }

    public int getTotalCapacity() { return rowCount * capacityPerRow; }

    public List<Book_Copy> getRow(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= rowCount) {
            System.out.println("Invalid row index.");
            return null;
        }
        return rows.get(rowIndex);
    }

    // --- Getters ---
    public String getShelfID()              { return shelfID; }
    public Book.Genre getCategory()             { return category; }
    public Room getRoom()                   { return room; }
    public int getRowCount()                { return rowCount; }
    public int getCapacityPerRow()          { return capacityPerRow; }
    public List<List<Book_Copy>> getRows()  { return rows; }


    public String toString() {
        return "Shelf[" + shelfID + "] Category: " + category.name()
            + " | " + (getTotalCapacity() - getFreeSpace()) + "/" + getTotalCapacity() + " books"
            + " | Rows: " + rowCount + " x " + capacityPerRow
            + " | Room: " + room.getRoomID();
    }
}
