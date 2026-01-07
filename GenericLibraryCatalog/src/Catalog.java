
import java.util.*;

/**
 * Generic Catalog that can store any LibraryItem with any ID type.
 *
 * T  = item type (e.g., Book, DVD, Magazine)
 * ID = item ID type (e.g., String, Integer)
 */
public class Catalog<T extends LibraryItem<ID>, ID> {

    // Map makes retrieval and deletion by ID fast and simple.
    private final Map<ID, T> items = new LinkedHashMap<>();

    /**
     * Adds a new item. If an item with the same ID exists, it will be replaced.
     */
    public void addItem(T item) {
        items.put(item.getItemID(), item);
    }

    /**
     * Removes an item by ID.
     * @throws ItemNotFoundException if the ID does not exist.
     */
    public void removeItem(ID id) throws ItemNotFoundException {
        if (!items.containsKey(id)) {
            throw new ItemNotFoundException("Cannot remove: item with ID '" + id + "' does not exist.");
        }
        items.remove(id);
    }

    /**
     * Retrieves item details by ID.
     * @throws ItemNotFoundException if not found.
     */
    public T getItem(ID id) throws ItemNotFoundException {
        T item = items.get(id);
        if (item == null) {
            throw new ItemNotFoundException("Item with ID '" + id + "' not found.");
        }
        return item;
    }

    /**
     * Returns a snapshot list of items for display.
     */
    public List<T> listItems() {
        return new ArrayList<>(items.values());
    }

    public boolean containsId(ID id) {
        return items.containsKey(id);
    }

    public int size() {
        return items.size();
    }

    /**
     * Generic helper method:
     * Finds items by title keyword (works for any T).
     */
    public List<T> findByTitleKeyword(String keyword) {
        if (keyword == null) keyword = "";
        String k = keyword.trim().toLowerCase();

        List<T> result = new ArrayList<>();
        for (T item : items.values()) {
            if (item.getTitle().toLowerCase().contains(k)) {
                result.add(item);
            }
        }
        return result;
    }
}
