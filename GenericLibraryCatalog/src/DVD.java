
public class DVD extends LibraryItem<Integer> {
    private final int durationMinutes;

    public DVD(Integer itemID, String title, String author, int durationMinutes) {
        super(itemID, title, author);
        if (durationMinutes <= 0) throw new IllegalArgumentException("durationMinutes must be > 0");
        this.durationMinutes = durationMinutes;
    }

    public int getDurationMinutes() { return durationMinutes; }

    @Override
    public String getItemType() { return "DVD"; }

    @Override
    public String toString() {
        return super.toString() + " | duration=" + durationMinutes + "min";
    }
}
