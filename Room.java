import java.util.ArrayList;
import java.util.List;

public class Room {
    private String roomID;
    private String roomName;
    private List<Shelf> shelves;

    private static List<Room> allRooms = new ArrayList<>();

    public Room(String roomID, String roomName) {
        this.roomID   = roomID;
        this.roomName = roomName;
        this.shelves  = new ArrayList<>();
    }

    // --- Static list methods ---
    public static void addRoom(Room r)              { allRooms.add(r); }
    public static List<Room> getAllRooms()           { return allRooms; }
    public static void setAllRooms(List<Room> list) { allRooms = list; }

    public static Room findByID(String roomID) {
        for (Room r : allRooms)
            if (r.getRoomID().equals(roomID)) return r;
        return null;
    }

    // --- Shelf management ---
    public void addShelf(Shelf s)    { shelves.add(s); }
    public void removeShelf(Shelf s) { shelves.remove(s); }

    public Shelf findShelfByCategory(String category) {
        if (category == null || category.isBlank()) return null;

        String normalized = category.trim().replace(' ', '_').toUpperCase();
        try {
            Book.Genre genre = Book.Genre.valueOf(normalized);
            for (Shelf s : shelves) {
                if (s.getCategory() == genre) return s;
            }
        } catch (IllegalArgumentException e) {
            // unknown genre string
        }
        return null;
    }

    public Shelf findShelfWithSpace() {
        for (Shelf s : shelves)
            if (!s.isFull()) return s;
        return null;
    }

    // --- Getters ---
    public String getRoomID()           { return roomID; }
    public String getRoomName()         { return roomName; }
    public List<Shelf> getShelves()     { return shelves; }

    @Override
    public String toString() {
        return "Room[" + roomID + "] " + roomName
               + " | Shelves: " + shelves.size();
    }
}
