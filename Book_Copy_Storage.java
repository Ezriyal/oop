import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Book_Copy_Storage extends Storage {

    private static final String FILE = "book_copies.txt";

    @Override
    protected String getFileName() { return FILE; }

    public void save(List<Book_Copy> copies) {
        List<String> lines = new ArrayList<>();
        for (Book_Copy c : copies)
            lines.add(c.getCopyID() + "|" + c.getBook().getISBN() + "|"
                + (c.getShelf() != null ? c.getShelf().getShelfID() : "NONE") + "|"
                + c.getBarcodeNumber() + "|" + c.getStatus().name() + "|"
                + (c.getPendingBorrower() != null ? c.getPendingBorrower().getUserID() : "NONE"));
        writeLines(lines);
    }

    public List<Book_Copy> load(HashMap<String, Book> books, HashMap<String, Shelf> shelves) {
    List<Book_Copy> list = new ArrayList<>();
    for (String line : readLines()) {
        String[] p = line.split("\\|");
        if (p.length < 5) continue;
        Book book   = books.get(p[1]);
        Shelf shelf = p[2].equals("NONE") ? null : shelves.get(p[2]);
        if (book == null) continue;
        Book_Copy copy = new Book_Copy(p[0], book, shelf, p[3]);
        if (shelf != null) shelf.addCopy(copy);
        switch (Book_Copy.Status.valueOf(p[4])) {
            case RESERVED:         copy.reserve();                     break;
            case PENDING_APPROVAL: copy.reserve(); copy.requestLoan(); break;
            case LOANED:           copy.reserve(); copy.requestLoan();
                                   copy.approveLoan();                 break;
            default: break;
        }
   
        if (p.length >= 6 && !p[5].equals("NONE"))
            copy.setPendingBorrowerID(p[5]);
        book.addCopy(copy);
        list.add(copy);
    }
    return list;
}
}
