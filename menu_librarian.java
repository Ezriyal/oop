import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class menu_librarian extends menu {

    private librarian currentLibrarian;

    public menu_librarian(librarian l) {
        this.currentLibrarian = l;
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
                public void display_menu_button() { System.out.print("2 - Add Book"); }
                @Override
                public void change_to_menu() { handleAddBook(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("3 - Add Book Copy"); }
                @Override
                public void change_to_menu() { handleAddCopy(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("4 - Toggle Placement Mode"); }
                @Override
                public void change_to_menu() { handleTogglePlacement(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("5 - Move Book Copy"); }
                @Override
                public void change_to_menu() { handleMoveCopy(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("6 - Approve Loan"); }
                @Override
                public void change_to_menu() { handleApproveLoan(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("7 - Process Return"); }
                @Override
                public void change_to_menu() { handleProcessReturn(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("8 - Restrict Customer"); }
                @Override
                public void change_to_menu() { handleRestrictCustomer(); }
            },
            new menu_button() {
                @Override   
                public void display_menu_button() { System.out.print("9 - Lift Restriction"); }
                @Override
                public void change_to_menu() { handleLiftRestriction(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("10 - My Dashboard"); }
                @Override
                public void change_to_menu() { currentLibrarian.showDashboard(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("11 - Logout"); }
                @Override
                public void change_to_menu() { System.out.println("Logged out."); }
            }
        };
        menu_graph_list = new menu_graph[]{};
    }

    private void handleAddBook() {
        Scanner sc = menu.getScanner();
        System.out.print("ISBN: ");      String isbn   = sc.nextLine();
        if (LibraryDatabase.bookExists(isbn)) {
            System.out.println("A book with this ISBN already exists.");
            return;
        }
        System.out.print("Title: ");     String title  = sc.nextLine();
        System.out.print("Author: ");    String author = sc.nextLine();
        System.out.print("Publisher: "); String pub    = sc.nextLine();
        System.out.print("Year: ");
        int year;
        try {
            year = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid year.");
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
            currentLibrarian.addBook(new Book(isbn, title, author, genre, pub, year));
        } 
        catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    private void handleAddCopy() {
        Scanner sc = menu.getScanner();
        System.out.print("ISBN of book: "); String isbn = sc.nextLine();
        Book book = LibraryDatabase.getBook(isbn);
        if (book == null) { System.out.println("Book not found."); return; }
        String copyID  = LibraryDatabase.generateCopyID();
        String barcode = LibraryDatabase.generateBarcode(); // auto generated
        Book_Copy copy = new Book_Copy(copyID, book, null, barcode);
        currentLibrarian.addBookCopy(copy);
        System.out.println("Barcode assigned: " + barcode);
        if (librarian.getPlacementMode() == librarian.PlacementMode.MANUAL)
            handleManualPlacement(copy);
    }
    private void handleApproveLoan() {
        if (librarian.getPendingApprovalList().isEmpty()) {
            System.out.println("No pending approvals.");
            return;
        }
        System.out.println("Pending approvals:");
        for (int i = 0; i < librarian.getPendingApprovalList().size(); i++)
            System.out.println(i + " - " + librarian.getPendingApprovalList().get(i).getBook().getTitle());
        System.out.print("Pick a number (or -1 to cancel):  ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index == -1) return;
            if (index < 0 || index >= librarian.getPendingApprovalList().size()) {
                System.out.println("Invalid selection.");
                return;
            }
            currentLibrarian.approveLoan(librarian.getPendingApprovalList().get(index));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private void handleTogglePlacement() {
        if (librarian.getPlacementMode() == librarian.PlacementMode.AUTOMATIC) {
            librarian.setPlacementMode(librarian.PlacementMode.MANUAL);
            System.out.println("Placement mode set to MANUAL.");
        } else {
            librarian.setPlacementMode(librarian.PlacementMode.AUTOMATIC);
            System.out.println("Placement mode set to AUTOMATIC.");
        }
    }

    private void handleManualPlacement(Book_Copy copy) {
        Shelf shelf = pickShelf("Pick a room");
        if (shelf == null) return;
        if (shelf.isFull()) { System.out.println("Shelf is full, try another."); return; }
        shelf.addCopy(copy);
        System.out.println("Copy placed on shelf: " + shelf.getShelfID());
    }

    private void handleMoveCopy() {
        // pick source shelf
        Shelf fromShelf = pickShelf("Pick room to move FROM");
        if (fromShelf == null) return;

        // show copies on that shelf
        List<Book_Copy> allCopies = new ArrayList<>();
        for (List<Book_Copy> row : fromShelf.getRows())
            allCopies.addAll(row);
        if (allCopies.isEmpty()) { System.out.println("No copies on this shelf."); return; }

        System.out.println("Copies on " + fromShelf.getShelfID() + ":");
        for (int i = 0; i < allCopies.size(); i++)
            System.out.println(i + " - " + allCopies.get(i));
        System.out.print("Pick a copy to move (or -1 to cancel): ");
        int copyIndex;
        try {
            copyIndex = Integer.parseInt(menu.getScanner().nextLine());
            if (copyIndex == -1) return;
            if (copyIndex < 0 || copyIndex >= allCopies.size()) {
                System.out.println("Invalid selection."); return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number."); return;
        }

        Book_Copy selectedCopy = allCopies.get(copyIndex);

        // pick destination shelf
        Shelf toShelf = pickShelf("Pick room to move TO");
        if (toShelf == null) return;
        if (toShelf == fromShelf) { System.out.println("Copy is already on this shelf."); return; }
        if (toShelf.isFull()) { System.out.println("Target shelf is full."); return; }

        fromShelf.removeCopy(selectedCopy);
        toShelf.addCopy(selectedCopy);
        System.out.println("Moved " + selectedCopy.getCopyID()
            + " from " + fromShelf.getShelfID()
            + " to " + toShelf.getShelfID());
    }

    private void handleProcessReturn() {
        if (librarian.getLoanedBookList().isEmpty()) {
            System.out.println("No active loans.");
            return;
        }
        System.out.println("Active loans:");
        for (int i = 0; i < librarian.getLoanedBookList().size(); i++)
            System.out.println(i + " - " + librarian.getLoanedBookList().get(i).getBook().getTitle());
        System.out.print("Pick a number (or -1 to cancel):  ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index == -1) return;
            if (index < 0 || index >= librarian.getLoanedBookList().size()) {
                System.out.println("Invalid selection.");
                return;
            }
            currentLibrarian.processReturn(librarian.getLoanedBookList().get(index));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    

    private void handleRestrictCustomer() {
        customer c = pickCustomer();
        if (c == null) return;
        currentLibrarian.restrictCustomer(c.getUserID());
    }

    private void handleLiftRestriction() {
        customer c = pickCustomer();
        if (c == null) return;
        c.setHasRestriction(false);
        System.out.println("Restriction lifted for " + c.getName());
    }
    // Helper methods for picking customers and shelves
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

    private Shelf pickShelf(String prompt) {
        List<Room> rooms = new ArrayList<>(LibraryDatabase.getAllRooms().values());
        if (rooms.isEmpty()) { System.out.println("No rooms found."); return null; }

        System.out.println("Rooms:");
        for (int i = 0; i < rooms.size(); i++)
            System.out.println(i + " - " + rooms.get(i).getRoomID()
                + " | " + rooms.get(i).getRoomName());
        System.out.print(prompt + " (or -1 to cancel): ");
        int roomIndex;
        try {
            roomIndex = Integer.parseInt(menu.getScanner().nextLine());
            if (roomIndex == -1) return null;
            if (roomIndex < 0 || roomIndex >= rooms.size()) {
                System.out.println("Invalid selection."); return null;
            }
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number."); return null;
        }

        Room selectedRoom = rooms.get(roomIndex);
        List<Shelf> shelves = selectedRoom.getShelves();
        if (shelves.isEmpty()) { System.out.println("No shelves in this room."); return null; }

        System.out.println("Shelves in " + selectedRoom.getRoomName() + ":");
        for (int i = 0; i < shelves.size(); i++)
            System.out.println(i + " - " + shelves.get(i));
        System.out.print("Pick a shelf (or -1 to cancel): ");
        try {
            int shelfIndex = Integer.parseInt(menu.getScanner().nextLine());
            if (shelfIndex == -1) return null;
            if (shelfIndex < 0 || shelfIndex >= shelves.size()) {
                System.out.println("Invalid selection."); return null;
            }
            return shelves.get(shelfIndex);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number."); return null;
        }
    }   
    public void run() {
        while (true) {
            display_menu();
            wait_for_input();
            if (input.equals("11")) break; // logout
            change_menu(input);
        }
    }
}import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class menu_librarian extends menu {

    private librarian currentLibrarian;

    public menu_librarian(librarian l) {
        this.currentLibrarian = l;
        x = 40;
        y = 12;
        menu_button_list = new menu_button[]{
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("1 - Add Book"); }
                @Override
                public void change_to_menu() { handleAddBook(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("2 - Add Book Copy"); }
                @Override
                public void change_to_menu() { handleAddCopy(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("3 - Approve Loan"); }
                @Override
                public void change_to_menu() { handleApproveLoan(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("4 - Process Return"); }
                @Override
                public void change_to_menu() { handleProcessReturn(); }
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
                public void display_menu_button() { System.out.print("7 - My Dashboard"); }
                @Override
                public void change_to_menu() { currentLibrarian.showDashboard(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("8 - Logout"); }
                @Override
                public void change_to_menu() { System.out.println("Logged out."); }
            }
        };
        menu_graph_list = new menu_graph[]{};
    }

    private void handleAddBook() {
        Scanner sc = menu.getScanner();
        System.out.print("ISBN: ");      String isbn   = sc.nextLine();
        if (LibraryDatabase.bookExists(isbn)) {
            System.out.println("A book with this ISBN already exists.");
            return;
        }
        System.out.print("Title: ");     String title  = sc.nextLine();
        System.out.print("Author: ");    String author = sc.nextLine();
        System.out.print("Publisher: "); String pub    = sc.nextLine();
        System.out.print("Year: ");
        int year;
        try {
            year = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid year.");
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
            currentLibrarian.addBook(new Book(isbn, title, author, genre, pub, year));
        } 
        catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    private void handleAddCopy() {
        Scanner sc = menu.getScanner();
        System.out.print("ISBN of book: "); String isbn    = sc.nextLine();
        System.out.print("Barcode: ");      String barcode = sc.nextLine();
        Book book = LibraryDatabase.getBook(isbn);
        if (book == null) { System.out.println("Book not found."); return; }
        String copyID = LibraryDatabase.generateCopyID(); // auto generate
        currentLibrarian.addBookCopy(new Book_Copy(copyID, book, null, barcode));
    }
    private void handleApproveLoan() {
        if (librarian.getPendingApprovalList().isEmpty()) {
            System.out.println("No pending approvals.");
            return;
        }
        System.out.println("Pending approvals:");
        for (int i = 0; i < librarian.getPendingApprovalList().size(); i++)
            System.out.println(i + " - " + librarian.getPendingApprovalList().get(i).getBook().getTitle());
        System.out.print("Pick a number (or -1 to cancel):  ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index == -1) return;
            if (index < 0 || index >= librarian.getPendingApprovalList().size()) {
                System.out.println("Invalid selection.");
                return;
            }
            currentLibrarian.approveLoan(librarian.getPendingApprovalList().get(index));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private void handleProcessReturn() {
        if (librarian.getLoanedBookList().isEmpty()) {
            System.out.println("No active loans.");
            return;
        }
        System.out.println("Active loans:");
        for (int i = 0; i < librarian.getLoanedBookList().size(); i++)
            System.out.println(i + " - " + librarian.getLoanedBookList().get(i).getBook().getTitle());
        System.out.print("Pick a number (or -1 to cancel):  ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index == -1) return;
            if (index < 0 || index >= librarian.getLoanedBookList().size()) {
                System.out.println("Invalid selection.");
                return;
            }
            currentLibrarian.processReturn(librarian.getLoanedBookList().get(index));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    

    private void handleRestrictCustomer() {
        customer c = pickCustomer();
        if (c == null) return;
        currentLibrarian.restrictCustomer(c.getUserID());
    }

    private void handleLiftRestriction() {
        customer c = pickCustomer();
        if (c == null) return;
        c.setHasRestriction(false);
        System.out.println("Restriction lifted for " + c.getName());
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

    public void run() {
        while (true) {
            display_menu();
            wait_for_input();
            if (input.equals("8")) break; // logout
            change_menu(input);
        }
    }
}
