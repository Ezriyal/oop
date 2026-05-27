import java.util.Scanner;

public class menu_customer extends menu {

    private customer currentCustomer;

    public menu_customer(customer c) {
        this.currentCustomer = c;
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
                public void display_menu_button() { System.out.print("2 - Search by Title"); }
                @Override
                public void change_to_menu() { handleSearchByTitle(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("3 - Search by Author"); }
                @Override
                public void change_to_menu() { handleSearchByAuthor(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("4 - Search by Genre"); }
                @Override
                public void change_to_menu() { handleSearchByGenre(); }
            },
            new menu_button() {
            @Override
                public void display_menu_button() { System.out.print("5 - Request/Reserve a Book"); }
                @Override
                public void change_to_menu() { handleRequestBook(); }
            },

            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("6 - My Dashboard"); }
                @Override
                public void change_to_menu() { currentCustomer.showDashboard(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("7 - Logout"); }
                @Override
                public void change_to_menu() {
                    System.out.println("Logged out.");
                    clear_menu();
                }
            }
        };
        menu_graph_list = new menu_graph[]{};
    }

    private void handleSearchByTitle() {
        Scanner sc = menu.getScanner();
        System.out.print("Enter title: ");
        currentCustomer.searchByTitle(sc.nextLine());
    }

    private void handleSearchByAuthor() {
        Scanner sc = menu.getScanner();
        System.out.print("Enter author: ");
        currentCustomer.searchByAuthor(sc.nextLine());
    }

    private void handleSearchByGenre() {
        Scanner sc = menu.getScanner();
        System.out.println("Genres: ");
        for (Book.Genre g : Book.Genre.values())
            System.out.println("  " + g.ordinal() + " - " + g.name());
        System.out.print("Pick a number (or -1 to cancel):  ");
        try {
            int index = Integer.parseInt(sc.nextLine());
            if (index == -1) return;
            if (index < 0 || index >= Book.Genre.values().length) {
                System.out.println("Invalid genre number.");
                return;
            }
            currentCustomer.searchByGenre(Book.Genre.values()[index]);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    private void handleRequestBook() {
        Scanner sc = menu.getScanner();
        System.out.print("Enter ISBN: ");
        currentCustomer.requestBook(sc.nextLine());
    }

 
    public void run() {

    // show notifications as soon as customer enters their menu
    for (Reservation r : LibraryDatabase.getAllReservations().values()) {
        if (r.getNotifiedCustomer() == currentCustomer) {
            System.out.println("*** BOOK AVAILABLE: \"" + r.getBook().getTitle()
                + "\" — loan it before " + r.getNotifiedDeadline() + "! ***");
        }
    }

        while (true) {
            display_menu();
            wait_for_input();
            if (input.equals("7")) break; // logout
            change_menu(input);
        }
    }
}
