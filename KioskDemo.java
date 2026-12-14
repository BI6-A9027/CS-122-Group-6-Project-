import java.util.ArrayList;
import java.util.Scanner;

public class KioskDemo {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Master catalog array
        LibraryItem[] masterCatalog = {
            new Book("Dune", "Sci-Fi", 42),
            new Book("Project Hail Mary", "Sci-Fi", 35),
            new Book("The Hound of the Baskervilles", "Mystery", 29),
            new Book("The Hobbit", "Fantasy", 38),
            new Book("The Martian", "Sci-Fi", 33),
            new Book("Murder on the Orient Express", "Mystery", 31),
            new DVDMovie("The Dark Knight", "Action", 58),
            new DVDMovie("Jurassic Park", "Sci-Fi", 47),
            new DVDMovie("The Lord of the Rings: The Fellowship of the Ring", "Fantasy", 45),
            new DVDMovie("Knives Out", "Mystery", 39),
            new VideoGame("The Witcher 3", "Fantasy", 64),
            new VideoGame("Spider-Man 2", "Action", 51),
            new VideoGame("Mass Effect Legendary Edition", "Sci-Fi", 43),
            new VideoGame("L.A. Noire", "Mystery", 27),
            new VideoGame("Hogwarts Legacy", "Fantasy", 49)
        };

        RecommendationEngine engine = new RecommendationEngine();

        // Scenario A: First-time customer (0 history)
        Customer patron = new Customer("Jordan", 10);
        engine.runRecommendations(patron, masterCatalog, scanner);

        // Simulate patron checking out "Dune" (index 0)
        masterCatalog[0].checkOut();
        patron.addToHistory(masterCatalog[0]);

        // Scenario B: Returning customer (now has Sci-Fi in history)
        engine.runRecommendations(patron, masterCatalog, scanner);

        scanner.close();
    }

    // Local fallbacks for item types when they are not supplied by another source file.
    private static class Book extends LibraryItem {
        Book(String title, String genre, int popularity) {
            super(title, genre, popularity);
        }
    }

    private static class DVDMovie extends LibraryItem {
        DVDMovie(String title, String genre, int popularity) {
            super(title, genre, popularity);
        }
    }
}

// Local fallback for the customer model when it is not supplied by another source file.
class Customer {
    private final String name;
    private final int budget;
    private final ArrayList<LibraryItem> history = new ArrayList<>();

    Customer(String name, int budget) {
        this.name = name;
        this.budget = budget;
    }

    String getName() {
        return name;
    }

    public int getBudget() {
        return budget;
    }

    ArrayList<LibraryItem> getHistory() {
        return history;
    }

    void addToHistory(LibraryItem item) {
        getHistory().add(item);
    }
}