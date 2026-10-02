import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Shelf_Storage extends Storage {

    private static final String FILE = "shelves.txt";

    @Override
    protected String getFileName() { return FILE; }

    public void save(List<Shelf> shelves) {
        List<String> lines = new ArrayList<>();
        for (Shelf s : shelves)
            lines.add(s.getShelfID() + "|" + s.getCategory().name() + "|"
                + s.getRoom().getRoomID() + "|" + s.getRowCount() + "|" + s.getCapacityPerRow());
        writeLines(lines);
    }

    public List<Shelf> load(HashMap<String, Room> rooms) {
        List<Shelf> list = new ArrayList<>();
        for (String line : readLines()) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            Room room = rooms.get(p[2]);
            if (room == null) continue;
            Shelf shelf = new Shelf(p[0], Book.Genre.valueOf(p[1]), room,
                    Integer.parseInt(p[3]), Integer.parseInt(p[4]));
            room.addShelf(shelf);
            list.add(shelf);
        }
        return list;
    }
}
