import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogTest {

    @Test
    void addAndGetBook_success() throws Exception {
        Catalog<Book, String> catalog = new Catalog<>();
        Book book = new Book("B-1", "Java Generics", "Some Author", "123");
        catalog.addItem(book);

        assertEquals(1, catalog.size());
        assertTrue(catalog.containsId("B-1"));
        assertEquals("Java Generics", catalog.getItem("B-1").getTitle());
    }

    @Test
    void removeExistingItem_success() throws Exception {
        Catalog<DVD, Integer> catalog = new Catalog<>();
        DVD dvd = new DVD(10, "Interstellar", "Christopher Nolan", 169);
        catalog.addItem(dvd);

        catalog.removeItem(10);

        assertEquals(0, catalog.size());
        assertFalse(catalog.containsId(10));
    }

    @Test
    void removeNonExistentItem_throws() {
        Catalog<Magazine, String> catalog = new Catalog<>();
        assertThrows(ItemNotFoundException.class, () -> catalog.removeItem("M-404"));
    }

    @Test
    void getNonExistentItem_throws() {
        Catalog<Book, String> catalog = new Catalog<>();
        assertThrows(ItemNotFoundException.class, () -> catalog.getItem("B-404"));
    }

    @Test
    void worksWithDifferentItemTypesAndIdTypes() throws Exception {
        Catalog<Book, String> books = new Catalog<>();
        Catalog<DVD, Integer> dvds = new Catalog<>();

        books.addItem(new Book("B-2", "Effective Java", "Joshua Bloch", "9780134685991"));
        dvds.addItem(new DVD(99, "The Matrix", "Wachowskis", 136));

        assertEquals("Effective Java", books.getItem("B-2").getTitle());
        assertEquals("The Matrix", dvds.getItem(99).getTitle());
    }
}
