import java.util.ArrayList;
import java.util.List;

public class Book {
    private String ISBN;
    private String title;
    private String author;
    private Book.Genre genre;
    private String publisher;
    private int publicationYear;
    private List<Book_Copy> copies;
    public enum Genre {
    SCIENCE_FICTION,
    FANTASY,
    HISTORY,
    SCIENCE,
    BIOGRAPHY,
    MYSTERY,
    ROMANCE,
    TECHNOLOGY,
    PHILOSOPHY,
    CHILDREN
}
    // shared list of all books, loaded once at startup
    private static List<Book> allBooks = new ArrayList<>();

    public Book(String ISBN, String title, String author, Book.Genre genre,
                String publisher, int publicationYear) {
        this.ISBN            = ISBN;
        this.title           = title;
        this.author          = author;
        this.genre           = genre;
        this.publisher       = publisher;
        this.publicationYear = publicationYear;
        this.copies          = new ArrayList<>();
    }

    // --- Static list methods ---
    public static void addBook(Book b)              { allBooks.add(b); }
    public static List<Book> getAllBooks()           { return allBooks; }
    public static void setAllBooks(List<Book> list) { allBooks = list; }

    public static Book findByISBN(String ISBN) {
        for (Book b : allBooks)
            if (b.getISBN().equals(ISBN)) return b;
        return null;
    }

    public static Book findByTitle(String title) {
        for (Book b : allBooks)
            if (b.getTitle().toLowerCase().contains(title.toLowerCase())) return b;
        return null;
    }

    // --- Copy management ---
    public void addCopy(Book_Copy copy)  { copies.add(copy); }
    public List<Book_Copy> getCopies()   { return copies; }

    public Book_Copy getAvailableCopy() {
        for (Book_Copy copy : copies) {
            if (copy.getStatus() == Book_Copy.Status.AVAILABLE) return copy;
        }
        System.out.println("No available copy right now, try again later.");
        return null;
    }

    public int getAvailableCopyCount() {
        int count = 0;
        for (Book_Copy copy : copies)
            if (copy.getStatus() == Book_Copy.Status.AVAILABLE) count++;
        return count;
    }

    // --- Getters ---
    public String getISBN()          { return ISBN; }
    public String getTitle()         { return title; }
    public String getAuthor()        { return author; }
    public Book.Genre getGenre()         { return genre; }
    public String getPublisher()     { return publisher; }
    public int getPublicationYear()  { return publicationYear; }

    @Override
    public String toString() {
        return title + " by " + author + " [ISBN: " + ISBN + "] - "
               + getAvailableCopyCount() + " copy(ies) available";
    }
}
