public class test {
    public static void main(String[] args) {

        // --- STARTUP ---
        UserDatabase.loadAll();
        LibraryDatabase.loadAll();
/* 
        // --- TEST DATA (only add if empty) ---
        if (UserDatabase.getAllManagers().isEmpty()) {
            Manager m = new Manager("M1", "Ali Manager", "ali@mail.com", "11111111111",
                    Integer.toHexString("1234".hashCode()));
            UserDatabase.addManager(m);
            System.out.println("Test manager created: email=ali@mail.com password=1234");
        }

        if (UserDatabase.getAllLibrarians().isEmpty()) {
            librarian l = new librarian("L1", "Ayse Librarian", "ayse@mail.com", "22222222222",
                    Integer.toHexString("1234".hashCode()));
            UserDatabase.addLibrarian(l);
            System.out.println("Test librarian created: email=ayse@mail.com password=1234");
        }

        if (UserDatabase.getAllCustomers().isEmpty()) {
            customer c = new customer("C1", "Mehmet Customer", "mehmet@mail.com", "33333333333",
                    Integer.toHexString("1234".hashCode()));
            UserDatabase.addCustomer(c);
            System.out.println("Test customer created: email=mehmet@mail.com password=1234");
        }

        if (LibraryDatabase.getAllRooms().isEmpty()) {
            Room r = new Room("R1", "Main Room");
            LibraryDatabase.addRoom(r);

            Shelf s1 = new Shelf("S1", Book.Genre.SCIENCE_FICTION, r, 3, 10);
            Shelf s2 = new Shelf("S2", Book.Genre.HISTORY, r, 3, 10);
            r.addShelf(s1);
            r.addShelf(s2);
            LibraryDatabase.addShelf(s1);
            LibraryDatabase.addShelf(s2);

            Book b1 = new Book("978-0-1", "Dune", "Frank Herbert",
                    Book.Genre.SCIENCE_FICTION, "Chilton", 1965);
            Book b2 = new Book("978-0-2", "Sapiens", "Yuval Noah Harari",
                    Book.Genre.HISTORY, "Harper", 2011);
            LibraryDatabase.addBook(b1);
            LibraryDatabase.addBook(b2);

            Book_Copy c1 = new Book_Copy("CP1", b1, null, "BAR001");
            Book_Copy c2 = new Book_Copy("CP2", b1, null, "BAR002");
            Book_Copy c3 = new Book_Copy("CP3", b2, null, "BAR003");
            b1.addCopy(c1); b1.addCopy(c2);
            b2.addCopy(c3);
            BookPlacement.placeCopy(c1);
            BookPlacement.placeCopy(c2);
            BookPlacement.placeCopy(c3);
            LibraryDatabase.addCopy(c1);
            LibraryDatabase.addCopy(c2);
            LibraryDatabase.addCopy(c3);

            System.out.println("Test library data created.");
        }
/* */
        new menu_login().run();

        //standart bir durumda burda çalışmıyorlar ama ne olur ne olmaz
        UserDatabase.saveAll();
        LibraryDatabase.saveAll();
    }
}
