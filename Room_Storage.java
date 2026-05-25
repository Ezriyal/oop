import java.util.ArrayList;
import java.util.List;

public class Room_Storage extends Storage {

    private static final String FILE = "rooms.txt";

    @Override
    protected String getFileName() { return FILE; }

    public void save(List<Room> rooms) {
        List<String> lines = new ArrayList<>();
        for (Room r : rooms)
            lines.add(r.getRoomID() + "|" + r.getRoomName());
        writeLines(lines);
    }

    public List<Room> load() {
        List<Room> list = new ArrayList<>();
        for (String line : readLines()) {
            String[] p = line.split("\\|");
            if (p.length < 2) continue;
            list.add(new Room(p[0], p[1]));
        }
        return list;
    }
}
