import java.util.ArrayList;
import java.util.List;

public class Book_Storage extends Storage {

    private static final String FILE = "books.txt";

    @Override
    protected String getFileName() { return FILE; }

    public void save(List<Book> books) {
        List<String> lines = new ArrayList<>();
        for (Book b : books)
            lines.add(b.getISBN() + "|" + b.getTitle() + "|" + b.getAuthor() + "|"
                + b.getGenre().name() + "|" + b.getPublisher() + "|" + b.getPublicationYear());
        writeLines(lines);
    }

    public List<Book> load() {
        List<Book> list = new ArrayList<>();
        for (String line : readLines()) {
            String[] p = line.split("\\|");
            if (p.length < 6) continue;
            list.add(new Book(p[0], p[1], p[2],
                    Book.Genre.valueOf(p[3]), p[4], Integer.parseInt(p[5])));
        }
        return list;
    }
}
