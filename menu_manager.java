import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class menu_manager extends menu {

    private Manager currentManager;

    public menu_manager(Manager m) {
        this.currentManager = m;
        x = 40;
        y = 12;
        menu_button_list = new menu_button[]{
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("1 - Explore Library"); }
                @Override
                public void change_to_menu() { handleExploreLibrary(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("2 - Add Librarian"); }
                @Override
                public void change_to_menu() { handleAddLibrarian(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("3 - Remove Librarian"); }
                @Override
                public void change_to_menu() { handleRemoveLibrarian(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("4 - Remove Customer"); }
                @Override
                public void change_to_menu() { handleRemoveCustomer(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("5 - Restrict Customer"); }
                @Override
                public void change_to_menu() { handleRestrictCustomer(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("6 - Lift Restriction"); }
                @Override
                public void change_to_menu() { handleLiftRestriction(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("7 - Add Room"); }
                @Override
                public void change_to_menu() { handleAddRoom(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("8 - Add Shelf"); }
                @Override
                public void change_to_menu() { handleAddShelf(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("9 - My Dashboard"); }
                @Override
                public void change_to_menu() { currentManager.showDashboard(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("10 - Logout"); }
                @Override
                public void change_to_menu() { System.out.println("Logged out."); }
            }
        };
        menu_graph_list = new menu_graph[]{};
    }

   private void handleAddLibrarian() {
    Scanner sc = menu.getScanner();
    System.out.print("Name: ");       String name  = sc.nextLine();
    System.out.print("Email: ");      String email = sc.nextLine();

    if (UserDatabase.emailExists(email)) {
        System.out.println("This email is already registered.");
        return;
    }

    System.out.print("National ID: ");String natID = sc.nextLine();

    if (UserDatabase.nationalIDExists(natID)) {
        System.out.println("This National ID is already registered.");
        return;
    }

    System.out.print("Password: ");   String hash  = Integer.toHexString(sc.nextLine().hashCode());
    String userID = UserDatabase.generateLibrarianID();
    currentManager.addLibrarian(new librarian(userID, name, email, natID, hash));
    }

    private void handleRemoveLibrarian() {
        Scanner sc = menu.getScanner();  
        System.out.print("Enter librarian ID: ");
        currentManager.removeLibrarian(sc.nextLine());
    }


    private void handleRemoveCustomer() {
        Scanner sc = menu.getScanner();
        System.out.print("Enter customer ID: ");
        currentManager.removeCustomer(sc.nextLine());
    }

    private void handleRestrictCustomer() {
        customer c = pickCustomer();
        if (c == null) return;
        currentManager.restrictCustomer(c.getUserID()); // or currentManager
    }

    private void handleLiftRestriction() {
        Scanner sc = menu.getScanner();
        System.out.print("Enter customer ID: ");
        currentManager.liftRestriction(sc.nextLine());
    }

    private customer pickCustomer() {
        List<customer> list = new ArrayList<>(UserDatabase.getAllCustomers().values());
        if (list.isEmpty()) {
            System.out.println("No customers found.");
            return null;
        }
        System.out.println("Customers:");
        for (int i = 0; i < list.size(); i++)
            System.out.println(i + " - " + list.get(i).getUserID() 
                + " | " + list.get(i).getName() 
                + " | Restricted: " + list.get(i).isHasRestriction());
        System.out.print("Pick a number (or -1 to cancel): ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index == -1) return null;
            if (index < 0 || index >= list.size()) {
                System.out.println("Invalid selection.");
                return null;
            }
            return list.get(index);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
            return null;
        }
    }
    private void handleAddRoom() {
        Scanner sc = menu.getScanner();
        System.out.print("Room ID: ");   String roomID   = sc.nextLine();
        if (LibraryDatabase.roomExists(roomID)) {
            System.out.println("Room ID already exists.");
            return;
        }
        System.out.print("Room Name: "); String roomName = sc.nextLine();
        currentManager.addRoom(new Room(roomID, roomName));
    }

    private void handleAddShelf() {
        Scanner sc = menu.getScanner();
        System.out.print("Shelf ID: ");         String shelfID = sc.nextLine();
        if (LibraryDatabase.shelfExists(shelfID)) {
            System.out.println("Shelf ID already exists.");
            return;
        }
        System.out.print("Room ID: ");          String roomID  = sc.nextLine();
        System.out.print("Rows: ");
        int rows;
        try {
            rows = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number of rows.");
            return;
        }
        System.out.print("Capacity per row: ");
        int cap;
        try {
            cap = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid capacity.");
            return;
        }
        System.out.println("Genres: ");
        for (Book.Genre g : Book.Genre.values())
            System.out.println("  " + g.ordinal() + " - " + g.name());
        System.out.print("Pick a number: ");
        try {
            int index = Integer.parseInt(sc.nextLine());
            if (index < 0 || index >= Book.Genre.values().length) {
                System.out.println("Invalid genre number.");
                return;
            }
            Book.Genre genre = Book.Genre.values()[index];
            Room room = LibraryDatabase.getRoom(roomID);
            if (room == null) { System.out.println("Room not found."); return; }
            currentManager.addShelf(new Shelf(shelfID, genre, room, rows, cap));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    public void run() {
        while (true) {
            display_menu();
            wait_for_input();
            if (input.equals("10")) break; // logout
            change_menu(input);
        }
    }
}
