import java.util.ArrayList;
import java.util.List;

public class User_Storage extends Storage {

    private static final String CUSTOMER_FILE  = "customers.txt";
    private static final String LIBRARIAN_FILE = "librarians.txt";
    private static final String MANAGER_FILE   = "managers.txt";

    @Override
    protected String getFileName() { return CUSTOMER_FILE; } // default file

    // --- LOAD ---
    public List<customer> loadCustomers() {
        List<customer> list = new ArrayList<>();
        for (String line : readLinesFrom(CUSTOMER_FILE)) {
            String[] p = line.split("\\|");
            System.out.println("Reading line: " + line + " | parts: " + p.length); // debugging
            if (p.length < 6) continue;
            customer c = new customer(p[0], p[1], p[2], p[3], p[4]);
            c.setHasRestriction(Boolean.parseBoolean(p[5]));
            list.add(c);
        }
        return list;
    }

    public List<librarian> loadLibrarians() {
        List<librarian> list = new ArrayList<>();
        for (String line : readLinesFrom(LIBRARIAN_FILE)) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            list.add(new librarian(p[0], p[1], p[2], p[3], p[4]));
        }
        return list;
    }

    public List<Manager> loadManagers() {
        List<Manager> list = new ArrayList<>();
        for (String line : readLinesFrom(MANAGER_FILE)) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            list.add(new Manager(p[0], p[1], p[2], p[3], p[4]));
        }
        return list;
    }

    // --- SAVE ---
    public void updateCustomers(List<customer> customers) {
        List<String> lines = new ArrayList<>();
        for (customer c : customers)
            lines.add(c.getUserID() + "|" + c.getName() + "|" + c.getEmail() + "|"
                + c.getNationalID() + "|" + c.getPasswordHash() + "|" + c.isHasRestriction());
        writeLinesTo(CUSTOMER_FILE, lines);
    }

    public void updateLibrarians(List<librarian> librarians) {
        List<String> lines = new ArrayList<>();
        for (librarian l : librarians)
            lines.add(l.getUserID() + "|" + l.getName() + "|" + l.getEmail() + "|"
                + l.getNationalID() + "|" + l.getPasswordHash());
        writeLinesTo(LIBRARIAN_FILE, lines);
    }

    public void updateManagers(List<Manager> managers) {
        List<String> lines = new ArrayList<>();
        for (Manager m : managers)
            lines.add(m.getUserID() + "|" + m.getName() + "|" + m.getEmail() + "|"
                + m.getNationalID() + "|" + m.getPasswordHash());
        writeLinesTo(MANAGER_FILE, lines);
    }
}
