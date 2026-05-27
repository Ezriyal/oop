import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public abstract class menu {
    menu_button[] menu_button_list;
    menu_graph[] menu_graph_list;
    int x;
    int y;
    String input;

    // one shared scanner for the whole program
    private static Scanner scanner = new Scanner(System.in);

    public void display_menu() {
        for (int i = 0; i < x; i++) System.out.print("-");
        System.out.println();

        for (menu_button button : menu_button_list) {
            button.display_menu_button();
            System.out.println();
        }

        for (menu_graph graph : menu_graph_list) {
            graph.display_menu_graph();
            System.out.println();
        }

        int total_graph_height = 0;
        for (menu_graph graph : menu_graph_list)
            total_graph_height += graph.y;

        for (int i = 0; i < y - menu_button_list.length - total_graph_height; i++)
            System.out.println();

        for (int i = 0; i < x; i++) System.out.print("-");
        System.out.println();
    }

    public void wait_for_input() {
        System.out.print("Input: ");
        input = scanner.nextLine().trim(); // trim removes accidental spaces/newlines
    }

    public void change_menu(String input) {
        try {
            int index = Integer.parseInt(input) - 1; // 1 based to 0 based
            if (index >= 0 && index < menu_button_list.length)
                menu_button_list[index].change_to_menu();
            else
                System.out.println("Invalid input, try again.");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a number.");
        }
    }


    public void clear_menu() {
        for (int i = 0; i < 10; i++) System.out.println();
    }

    public static Scanner getScanner() { return scanner; }

    protected void handleExploreLibrary() {
        while (true) {
            // LEVEL 1: Rooms
            List<Room> rooms = new ArrayList<>(LibraryDatabase.getAllRooms().values());
            if (rooms.isEmpty()) { System.out.println("No rooms found."); return; }

            System.out.println("\n=== LIBRARY ===");
            for (int i = 0; i < rooms.size(); i++)
                System.out.println(i + " - " + rooms.get(i).getRoomName()
                    + " | Shelves: " + rooms.get(i).getShelves().size());
            System.out.print("Pick a room (or -1 to exit): ");
            int roomIndex;
            try {
                roomIndex = Integer.parseInt(scanner.nextLine());
                if (roomIndex == -1) return;
                if (roomIndex < 0 || roomIndex >= rooms.size()) {
                    System.out.println("Invalid selection."); continue;
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number."); continue;
            }

            Room selectedRoom = rooms.get(roomIndex);

            while (true) {
                // LEVEL 2: Shelves
                List<Shelf> shelves = selectedRoom.getShelves();
                if (shelves.isEmpty()) { System.out.println("No shelves in this room."); break; }

                System.out.println("\n=== " + selectedRoom.getRoomName().toUpperCase() + " ===");
                for (int i = 0; i < shelves.size(); i++)
                    System.out.println(i + " - " + shelves.get(i));
                System.out.print("Pick a shelf (or -1 to go back): ");
                int shelfIndex;
                try {
                    shelfIndex = Integer.parseInt(scanner.nextLine());
                    if (shelfIndex == -1) break;
                    if (shelfIndex < 0 || shelfIndex >= shelves.size()) {
                        System.out.println("Invalid selection."); continue;
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number."); continue;
                }

                Shelf selectedShelf = shelves.get(shelfIndex);

                while (true) {
                    // LEVEL 3: Rows
                    System.out.println("\n=== " + selectedShelf.getShelfID()
                        + " | " + selectedShelf.getCategory().name() + " ===");
                    for (int i = 0; i < selectedShelf.getRows().size(); i++) {
                        List<Book_Copy> row = selectedShelf.getRow(i);
                        System.out.println("Row " + i + " ["
                            + row.size() + "/" + selectedShelf.getCapacityPerRow() + "]");
                    }
                    System.out.print("Pick a row (or -1 to go back): ");
                    int rowIndex;
                    try {
                        rowIndex = Integer.parseInt(scanner.nextLine());
                        if (rowIndex == -1) break;
                        if (rowIndex < 0 || rowIndex >= selectedShelf.getRows().size()) {
                            System.out.println("Invalid selection."); continue;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number."); continue;
                    }

                    List<Book_Copy> row = selectedShelf.getRow(rowIndex);

                    while (true) {
                        // LEVEL 4: Book Copies
                        if (row.isEmpty()) { System.out.println("This row is empty."); break; }

                        System.out.println("\n=== ROW " + rowIndex + " ===");
                        for (int i = 0; i < row.size(); i++)
                            System.out.println(i + " - " + row.get(i));
                        System.out.print("Pick a copy for details (or -1 to go back): ");
                        int copyIndex;
                        try {
                            copyIndex = Integer.parseInt(scanner.nextLine());
                            if (copyIndex == -1) break;
                            if (copyIndex < 0 || copyIndex >= row.size()) {
                                System.out.println("Invalid selection."); continue;
                            }
                        } catch (NumberFormatException e) {
                            System.out.println("Please enter a valid number."); continue;
                        }

                        // LEVEL 5: Book details
                        Book_Copy selected = row.get(copyIndex);
                        Book book = selected.getBook();
                        System.out.println("\n=== BOOK DETAILS ===");
                        System.out.println("Title:     " + book.getTitle());
                        System.out.println("Author:    " + book.getAuthor());
                        System.out.println("ISBN:      " + book.getISBN());
                        System.out.println("Genre:     " + book.getGenre().name());
                        System.out.println("Publisher: " + book.getPublisher());
                        System.out.println("Year:      " + book.getPublicationYear());
                        System.out.println("Copy ID:   " + selected.getCopyID());
                        System.out.println("Barcode:   " + selected.getBarcodeNumber());
                        System.out.println("Status:    " + selected.getStatus());
                        System.out.println("Available copies: " + book.getAvailableCopyCount());
                        System.out.print("Press enter to go back...");
                        scanner.nextLine();
                    }
                }
            }
        }

        
    }
    
}
