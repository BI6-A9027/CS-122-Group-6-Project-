import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

public class RecommendationEngine {

    public void runRecommendations(Object customer, LibraryItem[] catalog, Scanner scanner) {
        // Case 1: First-time customer (no borrowing history)
        if (getHistoryCount(customer) == 0) {
            handleFirstTimeCustomer(catalog, scanner);
            return;
        }

        // Case 2 & 3: Returning customer menu
        System.out.println("\nWelcome back, " + getName(customer) + "! How would you like your recommendations?");
        System.out.println("1. Based on my borrowing history");
        System.out.println("2. Popular items in genres I've never tried");
        System.out.print("Enter choice (1 or 2): ");

        int choice = scanner.nextInt();
        scanner.nextLine(); // clear newline

        switch (choice) {
            case 1 -> recommendFromHistory(customer, catalog);
            case 2 -> recommendUnexploredPopular(customer, catalog);
            default -> System.out.println("Invalid selection.");
        }
    }

    // 1. First-Time Customer Survey
    private void handleFirstTimeCustomer(LibraryItem[] catalog, Scanner scanner) {
        System.out.println("\nWelcome! Since this is your first visit, let's find something you'll enjoy.");
        System.out.print("What genre do you like? (e.g., Sci-Fi, Fantasy, Mystery, Action): ");
        String preferredGenre = scanner.nextLine().trim();

        System.out.print("Do you prefer a Book, DVD, or Video Game? (or press Enter for any): ");
        String preferredType = scanner.nextLine().trim().toLowerCase();

        System.out.println("\n--- Recommended for Your First Checkout ---");
        boolean found = false;

        for (LibraryItem item : catalog) {
            if (item == null || item.isCheckedOut()) continue;

            boolean genreMatch = item.getGenre().equalsIgnoreCase(preferredGenre);
            String itemType = item.getClass().getSimpleName();
            boolean typeMatch = preferredType.isEmpty()
                    || (preferredType.contains("book") && itemType.equalsIgnoreCase("Book"))
                    || (preferredType.contains("dvd") && itemType.equalsIgnoreCase("DVD"))
                    || (preferredType.contains("game") && itemType.equalsIgnoreCase("VideoGame"));

            if (genreMatch && typeMatch) {
                System.out.println("- " + item);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No exact matches available right now. Check out our most popular item instead:");
            LibraryItem topPick = getMostPopular(catalog);
            if (topPick != null) System.out.println("- " + topPick);
        }
    }

    // 2. Recommend Based on Customer's Past History
    private void recommendFromHistory(Object customer, LibraryItem[] catalog) {
        LibraryItem[] history = getBorrowHistory(customer);
        // Use the genre of their most recently borrowed item
        String favoriteGenre = history[getHistoryCount(customer) - 1].getGenre();

        System.out.println("\n--- Because You Enjoyed " + favoriteGenre + " ---");
        boolean found = false;

        for (LibraryItem item : catalog) {
            if (item == null || item.isCheckedOut()) continue;

            if (item.getGenre().equalsIgnoreCase(favoriteGenre) && !hasAlreadyBorrowed(customer, item)) {
                System.out.println("- " + item);
                found = true;
            }
        }

        if (!found) {
            System.out.println("You've already checked out all our available " + favoriteGenre + " titles!");
        }
    }

    // 3. Recommend Popular Items in Genres They Have NEVER Picked
    private void recommendUnexploredPopular(Object customer, LibraryItem[] catalog) {
        System.out.println("\n--- Trending in Genres You Haven't Tried Yet ---");
        Map<String, List<LibraryItem>> itemsByGenre = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (LibraryItem item : catalog) {
            if (item == null || item.isCheckedOut()) continue;

            // Check if the customer has EVER borrowed any item with this genre
            if (!hasTriedGenre(customer, item.getGenre())) {
                itemsByGenre.computeIfAbsent(item.getGenre(), genre -> new ArrayList<>()).add(item);
            }
        }

        if (itemsByGenre.isEmpty()) {
            System.out.println("You've already explored every genre in our catalog!");
            return;
        }

        for (Map.Entry<String, List<LibraryItem>> entry : itemsByGenre.entrySet()) {
            System.out.println("\nTrending in " + entry.getKey() + ":");
            entry.getValue().sort(Comparator.comparingInt(LibraryItem::getBorrowCount).reversed());
            for (LibraryItem item : entry.getValue()) {
                System.out.println("- " + item);
            }
        }
    }

    // Helper: Check if customer already borrowed a specific item
    private boolean hasAlreadyBorrowed(Object customer, LibraryItem target) {
        LibraryItem[] history = getBorrowHistory(customer);
        for (int i = 0; i < getHistoryCount(customer); i++) {
            if (history[i].getTitle().equalsIgnoreCase(target.getTitle())) {
                return true;
            }
        }
        return false;
    }

    // Helper: Check if customer has ever borrowed any item in a given genre
    private boolean hasTriedGenre(Object customer, String genre) {
        LibraryItem[] history = getBorrowHistory(customer);
        for (int i = 0; i < getHistoryCount(customer); i++) {
            if (history[i].getGenre().equalsIgnoreCase(genre)) {
                return true;
            }
        }
        return false;
    }

    private int getHistoryCount(Object customer) {
        return (Integer) invoke(customer, "getHistoryCount");
    }

    private String getName(Object customer) {
        return (String) invoke(customer, "getName");
    }

    private LibraryItem[] getBorrowHistory(Object customer) {
        return (LibraryItem[]) invoke(customer, "getBorrowHistory");
    }

    private Object invoke(Object customer, String methodName) {
        try {
            return customer.getClass().getMethod(methodName).invoke(customer);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Customer must provide " + methodName + "()", e);
        }
    }

    // Helper: Find overall most popular available item
    private LibraryItem getMostPopular(LibraryItem[] catalog) {
        LibraryItem top = null;
        for (LibraryItem item : catalog) {
            if (item != null && !item.isCheckedOut()) {
                if (top == null || item.getBorrowCount() > top.getBorrowCount()) {
                    top = item;
                }
            }
        }
        return top;
    }
}