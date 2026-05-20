public class Book {
    private String ISBN; // Book ID number
    private String title;
    private String author;
    private String genre;
    private String publisher;
    private int publicationYear;
    private List<Book_Copy> copies; // all physical copies of this book

    public Book(String ISBN, String title, String author, String genre,
                String publisher, int publicationYear) {
        this.ISBN        = ISBN; 
        this.title       = title;
        this.author      = author;
        this.genre       = genre;
        this.publisher   = publisher;
        this.publicationYear = publicationYear;
        this.copies      = new ArrayList<>();
    }

    // Add a physical copy to this book's list
    public void addCopy(Book_Copy copy) {
        copies.add(copy);
    }

   
    public int getAvailableCopyCount() {
        int count = 0;
        for (Book_Copy copy : copies) {
            if (copy.getStatus() == Book_Copy.Status.AVAILABLE) count++;
        }
        return count;
    }

    // Find the first available copy for reservation
    public Book_Copy getAvailableCopy() {
        for (Book_Copy copy : copies) {
            if (copy.getStatus() == Book_Copy.Status.AVAILABLE) return copy;
        }
        System.out.println("no available copy right now try again later");
        return null;
    }

    // Getters
    public String getISBN(){
        return ISBN;
    }
    public String getTitle(){
        return title;
    }
    public String getAuthor(){
        return author;
    }
    public String getGenre(){
        return genre;
    }
    public List<Book_Copy> getCopies(){
        return copies;
    }

    @Override
    public String toString() {
        return title + " by " + author + " [ISBN: " + ISBN + "] - "
               + getAvailableCopyCount() + " copy(ies) available";
    }
}
