
public class Magazine extends LibraryItem<String> {
    private final int issueNumber;

    public Magazine(String itemID, String title, String author, int issueNumber) {
        super(itemID, title, author);
        if (issueNumber <= 0) throw new IllegalArgumentException("issueNumber must be > 0");
        this.issueNumber = issueNumber;
    }

    public int getIssueNumber() { return issueNumber; }

    @Override
    public String getItemType() { return "Magazine"; }

    @Override
    public String toString() {
        return super.toString() + " | issue=" + issueNumber;
    }
}
