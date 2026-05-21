import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class User_Storage {

    private static final String CUSTOMER_FILE  = "customers.txt";
    private static final String LIBRARIAN_FILE = "librarians.txt";
    private static final String MANAGER_FILE   = "managers.txt";

    // --- SAVE ---

    public static void saveCustomer(customer c) {
        appendToFile(CUSTOMER_FILE,
            c.getUserID() + "|" + c.getName() + "|" + c.getEmail() + "|"
            + c.getNationalID() + "|" + c.getPasswordHash() + "|" + c.isHasRestriction());
    }

    public static void saveLibrarian(librarian l) {
        appendToFile(LIBRARIAN_FILE,
            l.getUserID() + "|" + l.getName() + "|" + l.getEmail() + "|"
            + l.getNationalID() + "|" + l.getPasswordHash());
    }

    public static void saveManager(Manager m) {
        appendToFile(MANAGER_FILE,
            m.getUserID() + "|" + m.getName() + "|" + m.getEmail() + "|"
            + m.getNationalID() + "|" + m.getPasswordHash());
    }

    // --- LOAD ---

    public static List<customer> loadCustomers() {
        List<customer> list = new ArrayList<>();
        for (String line : readLines(CUSTOMER_FILE)) {
            String[] p = line.split("\\|");
            if (p.length < 6) continue;
            customer c = new customer(p[0], p[1], p[2], p[3], p[4]);
            c.setHasRestriction(Boolean.parseBoolean(p[5]));
            list.add(c);
        }
        return list;
    }

    public static List<librarian> loadLibrarians() {
        List<librarian> list = new ArrayList<>();
        for (String line : readLines(LIBRARIAN_FILE)) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            list.add(new librarian(p[0], p[1], p[2], p[3], p[4]));
        }
        return list;
    }

    public static List<Manager> loadManagers() {
        List<Manager> list = new ArrayList<>();
        for (String line : readLines(MANAGER_FILE)) {
            String[] p = line.split("\\|");
            if (p.length < 5) continue;
            list.add(new Manager(p[0], p[1], p[2], p[3], p[4]));
        }
        return list;
    }

    // --- UPDATE (rewrites the whole file) ---

    public static void updateCustomers(List<customer> customers) {
        List<String> lines = new ArrayList<>();
        for (customer c : customers) {
            lines.add(c.getUserID() + "|" + c.getName() + "|" + c.getEmail() + "|"
                + c.getNationalID() + "|" + c.getPasswordHash() + "|" + c.isHasRestriction());
        }
        writeLines(CUSTOMER_FILE, lines);
    }

    // --- LOGIN HELPER ---
    
    private static boolean matches(user u, String emailOrID, String passwordHash) {
            return (u.getEmail().equals(emailOrID) || u.getNationalID().equals(emailOrID))
                    && u.getPasswordHash().equals(passwordHash);
        }

    public static user login(String emailOrNationalID, String passwordHash) {
        for (customer c : loadCustomers())
            if (matches(c, emailOrNationalID, passwordHash)) return c;
        for (librarian l : loadLibrarians())
            if (matches(l, emailOrNationalID, passwordHash)) return l;
        for (Manager m : loadManagers())
            if (matches(m, emailOrNationalID, passwordHash)) return m;
        return null; // login failed
    }

   
    // --- FILE HELPERS ---

    private static void appendToFile(String filename, String line) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error saving to " + filename + ": " + e.getMessage());
        }
    }

    private static void writeLines(String filename, List<String> lines) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename, false))) {
            for (String line : lines) { bw.write(line); bw.newLine(); }
        } catch (IOException e) {
            System.out.println("Error writing " + filename + ": " + e.getMessage());
        }
    }

    private static List<String> readLines(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null)
                if (!line.isBlank()) lines.add(line);
        } catch (FileNotFoundException e) {
            // file doesn't exist yet, return empty list
        } catch (IOException e) {
            System.out.println("Error reading " + filename + ": " + e.getMessage());
        }
        return lines;
    }
}
