import java.util.List;
import java.util.Scanner;

public class LibraryApp {

    // Separate catalogs show the generic catalog works for different item and ID types.
    private static final Catalog<Book, String> bookCatalog = new Catalog<>();
    private static final Catalog<DVD, Integer> dvdCatalog = new Catalog<>();
    private static final Catalog<Magazine, String> magazineCatalog = new Catalog<>();

    public static void main(String[] args) {
        seedDemoData();

        try (Scanner sc = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMenu();
                String choice = sc.nextLine().trim();

                switch (choice) {
                    case "1" -> addItemFlow(sc);
                    case "2" -> removeItemFlow(sc);
                    case "3" -> viewCatalogFlow();
                    case "4" -> viewDetailsFlow(sc);
                    case "5" -> running = false;
                    default -> System.out.println("Invalid option. Please choose 1-5.");
                }

                System.out.println();
            }
        }

        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("=== Generic Library Catalog (CLI) ===");
        System.out.println("1) Add new item");
        System.out.println("2) Remove item");
        System.out.println("3) View current catalog");
        System.out.println("4) Retrieve item details");
        System.out.println("5) Exit");
        System.out.print("Choose an option: ");
    }

    private static void addItemFlow(Scanner sc) {
        System.out.println("Add Item Type: 1) Book  2) DVD  3) Magazine");
        System.out.print("Type: ");
        String type = sc.nextLine().trim();

        try {
            switch (type) {
                case "1" -> addBook(sc);
                case "2" -> addDvd(sc);
                case "3" -> addMagazine(sc);
                default -> System.out.println("Invalid type.");
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Input error: " + e.getMessage());
        }
    }

    private static void addBook(Scanner sc) {
        System.out.print("Book ID (String): ");
        String id = sc.nextLine().trim();

        System.out.print("Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Author: ");
        String author = sc.nextLine().trim();

        System.out.print("ISBN (optional): ");
        String isbn = sc.nextLine().trim();

        Book b = new Book(id, title, author, isbn);
        bookCatalog.addItem(b);
        System.out.println("Added: " + b);
    }

    private static void addDvd(Scanner sc) {
        System.out.print("DVD ID (Integer): ");
        Integer id = Integer.parseInt(sc.nextLine().trim());

        System.out.print("Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Director/Author: ");
        String author = sc.nextLine().trim();

        System.out.print("Duration minutes: ");
        int duration = Integer.parseInt(sc.nextLine().trim());

        DVD dvd = new DVD(id, title, author, duration);
        dvdCatalog.addItem(dvd);
        System.out.println("Added: " + dvd);
    }

    private static void addMagazine(Scanner sc) {
        System.out.print("Magazine ID (String): ");
        String id = sc.nextLine().trim();

        System.out.print("Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Author/Editor: ");
        String author = sc.nextLine().trim();

        System.out.print("Issue number: ");
        int issue = Integer.parseInt(sc.nextLine().trim());

        Magazine m = new Magazine(id, title, author, issue);
        magazineCatalog.addItem(m);
        System.out.println("Added: " + m);
    }

    private static void removeItemFlow(Scanner sc) {
        System.out.println("Remove Item Type: 1) Book  2) DVD  3) Magazine");
        System.out.print("Type: ");
        String type = sc.nextLine().trim();

        try {
            switch (type) {
                case "1" -> {
                    System.out.print("Book ID: ");
                    String id = sc.nextLine().trim();
                    bookCatalog.removeItem(id);
                    System.out.println("Removed book with ID: " + id);
                }
                case "2" -> {
                    System.out.print("DVD ID: ");
                    Integer id = Integer.parseInt(sc.nextLine().trim());
                    dvdCatalog.removeItem(id);
                    System.out.println("Removed DVD with ID: " + id);
                }
                case "3" -> {
                    System.out.print("Magazine ID: ");
                    String id = sc.nextLine().trim();
                    magazineCatalog.removeItem(id);
                    System.out.println("Removed magazine with ID: " + id);
                }
                default -> System.out.println("Invalid type.");
            }
        } catch (ItemNotFoundException e) {
            // Graceful error handling for non-existent item removal
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format for ID.");
        }
    }

    private static void viewCatalogFlow() {
        System.out.println("--- BOOKS (" + bookCatalog.size() + ") ---");
        printList(bookCatalog.listItems());

        System.out.println("--- DVDS (" + dvdCatalog.size() + ") ---");
        printList(dvdCatalog.listItems());

        System.out.println("--- MAGAZINES (" + magazineCatalog.size() + ") ---");
        printList(magazineCatalog.listItems());
    }

    private static void viewDetailsFlow(Scanner sc) {
        System.out.println("Details Item Type: 1) Book  2) DVD  3) Magazine");
        System.out.print("Type: ");
        String type = sc.nextLine().trim();

        try {
            switch (type) {
                case "1" -> {
                    System.out.print("Book ID: ");
                    String id = sc.nextLine().trim();
                    System.out.println("Found: " + bookCatalog.getItem(id));
                }
                case "2" -> {
                    System.out.print("DVD ID: ");
                    Integer id = Integer.parseInt(sc.nextLine().trim());
                    System.out.println("Found: " + dvdCatalog.getItem(id));
                }
                case "3" -> {
                    System.out.print("Magazine ID: ");
                    String id = sc.nextLine().trim();
                    System.out.println("Found: " + magazineCatalog.getItem(id));
                }
                default -> System.out.println("Invalid type.");
            }
        } catch (ItemNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format for ID.");
        }
    }

    private static <T> void printList(List<T> items) {
        if (items.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        for (T item : items) {
            System.out.println(" - " + item);
        }
    }

    private static void seedDemoData() {
        bookCatalog.addItem(new Book("B-100", "Clean Code", "Robert C. Martin", "9780132350884"));
        dvdCatalog.addItem(new DVD(200, "Inception", "Christopher Nolan", 148));
        magazineCatalog.addItem(new Magazine("M-30", "National Geographic", "NatGeo Editors", 30));
    }
}
