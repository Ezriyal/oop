import java.util.HashMap;

public class UserDatabase {

    private static HashMap<String, customer>  customers  = new HashMap<>();
    private static HashMap<String, librarian> librarians = new HashMap<>();
    private static HashMap<String, Manager>   managers   = new HashMap<>();

    private static User_Storage userStorage = new User_Storage();

    // --- LOAD & SAVE ---
    public static void loadAll() {
        for (customer c  : userStorage.loadCustomers())  customers.put(c.getUserID(), c);
        for (librarian l : userStorage.loadLibrarians()) librarians.put(l.getUserID(), l);
        for (Manager m   : userStorage.loadManagers())   managers.put(m.getUserID(), m);

        System.out.println("Users loaded:");
        System.out.println(customers.size()  + " customers | " +
                           librarians.size() + " librarians | " +
                           managers.size()   + " managers");
    }

    public static void saveAll() {
        userStorage.updateCustomers(customers.values().stream().toList());
        userStorage.updateLibrarians(librarians.values().stream().toList());
        userStorage.updateManagers(managers.values().stream().toList());

        System.out.println("Users saved successfully.");
    }

    // --- LOGIN ---
    public static user login(String emailOrNationalID, String passwordHash) {
        for (customer c  : customers.values())
            if (matches(c, emailOrNationalID, passwordHash)) return c;
        for (librarian l : librarians.values())
            if (matches(l, emailOrNationalID, passwordHash)) return l;
        for (Manager m   : managers.values())
            if (matches(m, emailOrNationalID, passwordHash)) return m;
        return null;
    }

    private static boolean matches(user u, String emailOrID, String passwordHash) {
        return (u.getEmail().equals(emailOrID) || u.getNationalID().equals(emailOrID))
                && u.getPasswordHash().equals(passwordHash);
    }

public static String generateCustomerID() {
    int max = 0;
    for (String id : UserDatabase.getAllCustomers().keySet()) {
        try {
            int num = Integer.parseInt(id.substring(1));
            if (num > max) max = num;
        } catch (NumberFormatException e) {}
    }
    return "C" + (max + 1);
}

public static String generateLibrarianID() {
    int max = 0;
    for (String id : UserDatabase.getAllLibrarians().keySet()) {
        try {
            int num = Integer.parseInt(id.substring(1));
            if (num > max) max = num;
        } catch (NumberFormatException e) {}
    }
    return "L" + (max + 1);
}
public static boolean emailExists(String email) {
    for (customer c : customers.values())
        if (c.getEmail().equals(email)) return true;
    for (librarian l : librarians.values())
        if (l.getEmail().equals(email)) return true;
    for (Manager m : managers.values())
        if (m.getEmail().equals(email)) return true;
    return false;
}
public static boolean nationalIDExists(String nationalID) {
    for (customer c : customers.values())
        if (c.getNationalID().equals(nationalID)) return true;
    for (librarian l : librarians.values())
        if (l.getNationalID().equals(nationalID)) return true;
    for (Manager m : managers.values())
        if (m.getNationalID().equals(nationalID)) return true;
    return false;
}
    // --- LOOKUPS ---
    public static customer  getCustomer(String id)  { return customers.get(id); }
    public static librarian getLibrarian(String id) { return librarians.get(id); }
    public static Manager   getManager(String id)   { return managers.get(id); }

    // --- ADD ---
    public static void addCustomer(customer c)   { customers.put(c.getUserID(), c); }
    public static void addLibrarian(librarian l) { librarians.put(l.getUserID(), l); }
    public static void addManager(Manager m)     { managers.put(m.getUserID(), m); }

    // --- REMOVE ---
    public static void removeCustomer(String id)  { customers.remove(id); }
    public static void removeLibrarian(String id) { librarians.remove(id); }
    public static void removeManager(String id)   { managers.remove(id); }

    // --- GETTERS FOR FULL MAPS ---
    public static HashMap<String, customer>  getAllCustomers()  { return customers; }
    public static HashMap<String, librarian> getAllLibrarians() { return librarians; }
    public static HashMap<String, Manager>   getAllManagers()   { return managers; }
}
