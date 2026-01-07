
/**
 * Generic LibraryItem.
 * ID type is generic so you can use String, Integer, UUID, etc.
 */
public class LibraryItem<ID> {
    private final ID itemID;
    private String title;
    private String author; // for DVDs this can represent "director/producer" (kept per requirement)

    public LibraryItem(ID itemID, String title, String author) {
        if (itemID == null) throw new IllegalArgumentException("itemID cannot be null");
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be empty");
        if (author == null || author.isBlank()) throw new IllegalArgumentException("author cannot be empty");

        this.itemID = itemID;
        this.title = title;
        this.author = author;
    }

    public ID getItemID() {
        return itemID;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) throw new IllegalArgumentException("title cannot be empty");
        this.title = title;
    }

    public void setAuthor(String author) {
        if (author == null || author.isBlank()) throw new IllegalArgumentException("author cannot be empty");
        this.author = author;
    }

    /**
     * Subclasses can override getItemType() for nicer printing.
     */
    public String getItemType() {
        return "LibraryItem";
    }

    @Override
    public String toString() {
        return String.format("[%s] id=%s | title=\"%s\" | author=\"%s\"",
                getItemType(), String.valueOf(itemID), title, author);
    }
}
