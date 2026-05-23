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
                public void display_menu_button() { System.out.print("1 - Search by Title"); }
                @Override
                public void change_to_menu() { handleSearchByTitle(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("2 - Search by Author"); }
                @Override
                public void change_to_menu() { handleSearchByAuthor(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("3 - Search by Genre"); }
                @Override
                public void change_to_menu() { handleSearchByGenre(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("4 - Reserve a Book"); }
                @Override
                public void change_to_menu() { handleReserve(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("5 - Request Loan"); }
                @Override
                public void change_to_menu() { handleRequestLoan(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("6 - Return a Book"); }
                @Override
                public void change_to_menu() { handleReturn(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("7 - My Dashboard"); }
                @Override
                public void change_to_menu() { currentCustomer.showDashboard(); }
            },
            new menu_button() {
                @Override
                public void display_menu_button() { System.out.print("8 - Logout"); }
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
        System.out.print("Pick a number: ");
        try {
            int index = Integer.parseInt(sc.nextLine());
            if (index < 0 || index >= Book.Genre.values().length) {
                System.out.println("Invalid genre number.");
                return;
            }
            currentCustomer.searchByGenre(Book.Genre.values()[index]);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }
    private void handleReserve() {
        Scanner sc = menu.getScanner();
        System.out.print("Enter ISBN: ");
        currentCustomer.reserveBook(sc.nextLine());
    }

    private void handleRequestLoan() {
        if (currentCustomer.getReservations().isEmpty()) {
            System.out.println("You have no reservations.");
            return;
        }
        System.out.println("Your reservations:");
        for (int i = 0; i < currentCustomer.getReservations().size(); i++)
            System.out.println(i + " - " + currentCustomer.getReservations().get(i).getBook().getTitle());
        System.out.print("Pick a number: ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index < 0 || index >= currentCustomer.getReservations().size()) {
                System.out.println("Invalid selection.");
                return;
            }
            currentCustomer.requestLoan(currentCustomer.getReservations().get(index));
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
        }
    }

    private void handleReturn() {
        if (currentCustomer.getActiveLoans().isEmpty()) {
            System.out.println("You have no active loans.");
            return;
        }
        System.out.println("Your active loans:");
        for (int i = 0; i < currentCustomer.getActiveLoans().size(); i++)
            System.out.println(i + " - " + currentCustomer.getActiveLoans().get(i).getCopy().getBook().getTitle());
        System.out.print("Pick a number: ");
        try {
            int index = Integer.parseInt(menu.getScanner().nextLine());
            if (index < 0 || index >= currentCustomer.getActiveLoans().size()) {
                System.out.println("Invalid selection.");
                return;
            }
            currentCustomer.returnBook(currentCustomer.getActiveLoans().get(index).getCopy());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid number.");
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