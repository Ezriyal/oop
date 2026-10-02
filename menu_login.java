import java.util.Scanner;

public class menu_login extends menu {

    public menu_login() {
        x = 40;
        y = 10;
        menu_button_list = new menu_button[]{
            new menu_button() {
                @Override
                public void display_menu_button() {
                    System.out.print("1 - Login");
                }
                @Override
                public void change_to_menu() {
                    handleLogin();
                }
            },
            new menu_button() {
                @Override
                public void display_menu_button() {
                    System.out.print("2 - Register");
                }
                @Override
                public void change_to_menu() {
                    handleRegister();
                }
            },
            new menu_button() {
                @Override
                public void display_menu_button() {
                    System.out.print("3 - Exit");
                }
                @Override
                public void change_to_menu() {
                    System.out.println("Goodbye!");
                    UserDatabase.saveAll();
                    LibraryDatabase.saveAll();
                    System.exit(0);
                }
            }
        };
        menu_graph_list = new menu_graph[]{};
    }

    private void handleLogin() {
        Scanner sc = menu.getScanner();
        System.out.print("Email or National ID: ");
        String emailOrID = sc.nextLine();
        System.out.print("Password: ");
        String password = sc.nextLine();
        String hash = Integer.toHexString(password.hashCode());

        user loggedIn = UserDatabase.login(emailOrID, hash);
        if (loggedIn == null) {
            System.out.println("Wrong credentials, try again.");
            return;
        }

        System.out.println("Welcome " + loggedIn.getName() + "!");
        clear_menu();

        if      (loggedIn instanceof customer)  new menu_customer((customer) loggedIn).run();
        else if (loggedIn instanceof librarian) new menu_librarian((librarian) loggedIn).run();
        else if (loggedIn instanceof Manager)   new menu_manager((Manager) loggedIn).run();
    }

    private void handleRegister() {
    Scanner sc = menu.getScanner();
    System.out.print("Name: ");
    String name = sc.nextLine();
    System.out.print("Email: ");
    String email = sc.nextLine();

    if (UserDatabase.emailExists(email)) {
        System.out.println("This email is already registered.");
        return;
    }

    System.out.print("National ID: ");
    String nationalID = sc.nextLine();

    if (UserDatabase.nationalIDExists(nationalID)) {
        System.out.println("This National ID is already registered.");
        return;
    }

    System.out.print("Password: ");
    String hash = Integer.toHexString(sc.nextLine().hashCode());
    String userID = UserDatabase.generateCustomerID();

    customer c = new customer(userID, name, email, nationalID, hash);
    UserDatabase.addCustomer(c);
    System.out.println("Account created! You can now login.");
}

    public void run() {
        while (true) {
            display_menu();
            wait_for_input();
            change_menu(input);
        }
    }
}
