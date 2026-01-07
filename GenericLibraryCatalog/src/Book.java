public class Book extends LibraryItem<String> {
    private final String isbn;

    public Book(String itemID, String title, String author, String isbn) {
        super(itemID, title, author);
        this.isbn = (isbn == null) ? "" : isbn;
    }

    public String getIsbn() { return isbn; }

    @Override
    public String getItemType() { return "Book"; }

    @Override
    public String toString() {
        return super.toString() + (isbn.isBlank() ? "" : " | isbn=" + isbn);
    }
}
