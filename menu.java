import java.util.Scanner;
public abstract class menu {
    menu_button[] menu_button_list;
    menu_graph[] menu_graph_list;
    int x;
    int y;
    String input;
  
    public  void display_menu(){
    for(int i = 0; i < x; i++){
    System.out.print("-");
    }
    System.out.println();
    
    for(menu_button button: menu_button_list){
    button.display_menu_button();
    System.out.println();
    }
    
    for(menu_graph graph: menu_graph_list){
    graph.display_menu_graph();
    System.out.println();
    }

    int total_graph_height = 0;
    for(menu_graph graph: menu_graph_list){
    total_graph_height += graph.y;
    }


    for(int i = 0; i < y-menu_button_list.length-total_graph_height; i++){
    System.out.println();
    }

    for(int i = 0; i < x; i++){
    System.out.print("-");
    }
    System.out.println();

    }
    

    //1,2,3 gibi inputlarla tuşlara basılacak
    public void wait_for_input(){
    System.out.println("Waiting for input:");
    Scanner scanner = new Scanner(System.in);
    input = scanner.nextLine();
    scanner.close();
    }

    public void change_menu(String input){
       menu_button_list[Integer.parseInt(input)].change_to_menu();
    }



    public void clear_menu(){
        for(int i = 0; i < 10; i++){
        System.out.println();
        }
    }
}
