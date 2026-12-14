import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

public class KioskDemo {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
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

            randomizeBookAvailability(masterCatalog);

            RecommendationEngine engine = new RecommendationEngine();
            Customer patron = new Customer("Jordan", 10);

            while (true) {
                System.out.println("\n--- Library Kiosk ---");
                System.out.println("1. Get recommendations");
                System.out.println("2. View catalog");
                System.out.println("3. Check out an item");
                System.out.println("4. Return an item");
                System.out.println("5. Exit");

                int choice = readChoice(scanner, "Choose an option (1-5): ", 1, 5);
                if (choice == -1 || choice == 5) {
                    System.out.println("Goodbye!");
                    break;
                }

                switch (choice) {
                    case 1 -> engine.runRecommendations(patron, masterCatalog, scanner);
                    case 2 -> printCatalog(masterCatalog);
                    case 3 -> checkOutItem(patron, masterCatalog, scanner);
                    case 4 -> returnItem(patron, scanner);
                    default -> throw new IllegalStateException("Unexpected menu choice: " + choice);
                }
            }
        }
    }

    private static void randomizeBookAvailability(LibraryItem[] catalog) {
        Random random = new Random();
        for (LibraryItem item : catalog) {
            if (item instanceof Book && random.nextBoolean()) {
                item.checkOut();
            }
        }
    }

    private static void printCatalog(LibraryItem[] catalog) {
        System.out.println("\n--- Catalog ---");
        for (int i = 0; i < catalog.length; i++) {
            System.out.println((i + 1) + ". " + catalog[i]);
        }
    }

    private static void checkOutItem(Customer patron, LibraryItem[] catalog, Scanner scanner) {
        printCatalog(catalog);
        int selection = readChoice(scanner,
                "Enter the item number to check out (0 to cancel): ", 0, catalog.length);
        if (selection <= 0) {
            return;
        }

        LibraryItem item = catalog[selection - 1];
        if (patron.checkOutItem(item)) {
            System.out.println("Checked out: " + item.getTitle() + ". Due date: " + item.getDueDate());
        } else {
            System.out.println("That item is already checked out.");
        }
    }

    private static void returnItem(Customer patron, Scanner scanner) {
        ArrayList<LibraryItem> checkedOutItems = patron.getCheckedOutItems();
        if (checkedOutItems.isEmpty()) {
            System.out.println("You don't have any items to return.");
            return;
        }

        System.out.println("\n--- Your Checked-Out Items ---");
        for (int i = 0; i < checkedOutItems.size(); i++) {
            System.out.println((i + 1) + ". " + checkedOutItems.get(i));
        }

        int selection = readChoice(scanner,
                "Enter the item number to return (0 to cancel): ", 0, checkedOutItems.size());
        if (selection <= 0) {
            return;
        }

        LibraryItem item = checkedOutItems.get(selection - 1);
        if (patron.returnItem(item)) {
            System.out.println("Returned: " + item.getTitle());
        }
    }

    private static int readChoice(Scanner scanner, String prompt, int minimum, int maximum) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();
            if (!scanner.hasNextLine()) {
                return -1;
            }

            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= minimum && choice <= maximum) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("Invalid selection. Enter a number from " + minimum + " to " + maximum + ".");
        }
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

class Customer {
    private final String name;
    private final int budget;
    private final ArrayList<LibraryItem> history = new ArrayList<>();
    private final ArrayList<LibraryItem> checkedOutItems = new ArrayList<>();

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

    public int getHistoryCount() {
        return history.size();
    }

    public LibraryItem[] getBorrowHistory() {
        return history.toArray(new LibraryItem[0]);
    }

    public void addToHistory(LibraryItem item) {
        history.add(item);
    }

    public boolean checkOutItem(LibraryItem item) {
        if (item == null || item.isCheckedOut()) {
            return false;
        }

        item.checkOut();
        checkedOutItems.add(item);
        history.add(item);
        return true;
    }

    public ArrayList<LibraryItem> getCheckedOutItems() {
        return checkedOutItems;
    }

    public boolean returnItem(LibraryItem item) {
        if (item == null || !checkedOutItems.remove(item)) {
            return false;
        }

        item.returnItem();
        return true;
    }
}