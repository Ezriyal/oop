public abstract class menu_button {
    menu menu_to_change;

    //println ile bitirmeyin sonraki satıra geçme menu displayde
    //çok fazla şekilde tuş yapılabilir o yüzden boş bıraktım
    public abstract void display_menu_button();

    public void change_to_menu(){
        menu_to_change.clear_menu();
        menu_to_change.display_menu();
    }
    

    


}
