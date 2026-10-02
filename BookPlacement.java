import java.util.List;

public class BookPlacement {

    public static void placeCopy(Book_Copy copy) {
        Book book = copy.getBook();
        Book.Genre genre = book.getGenre();

        // Step 1: try to find a shelf with the same ISBN first (copies of same book stay together)
        Shelf isbnShelf = findShelfByISBN(book.getISBN());
        if (isbnShelf != null && !isbnShelf.isFull()) {
            isbnShelf.addCopy(copy);
            System.out.println("Placed on existing shelf with same book: " + isbnShelf.getShelfID());
            return;
        }

        // Step 2: try to find a shelf matching the genre with space
        Shelf genreShelf = findShelfWithSpace(genre);
        if (genreShelf != null) {
            genreShelf.addCopy(copy);
            System.out.println("Placed on genre shelf: " + genreShelf.getShelfID());
            return;
        }

        // Step 3: fallback - find any shelf with space
        for (Shelf s : LibraryDatabase.getAllShelves().values()) {
            if (!s.isFull()) {
                s.addCopy(copy);
                System.out.println("No genre shelf found, placed on: " + s.getShelfID());
                return;
            }
        }

        // Step 4: no space anywhere
        System.out.println("No available shelf space for: " + book.getTitle());
    }

    private static Shelf findShelfByISBN(String ISBN) {
        for (Shelf shelf : LibraryDatabase.getAllShelves().values()) {
            for (List<Book_Copy> row : shelf.getRows()) {
                for (Book_Copy copy : row) {
                    if (copy.getBook().getISBN().equals(ISBN)) return shelf;
                }
            }
        }
        return null;
    }

    private static Shelf findShelfWithSpace(Book.Genre genre) {
        for (Shelf shelf : LibraryDatabase.getAllShelves().values()) {
            if (shelf.getCategory() == genre && !shelf.isFull())
                return shelf;
        }
        return null;
    }
}
