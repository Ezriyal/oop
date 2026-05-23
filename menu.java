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
}
