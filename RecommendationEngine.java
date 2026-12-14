import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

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
        System.out.println("3. Choose a genre and media type");

        int choice = readIntegerChoice(scanner, "Enter choice (1-3): ", 1, 3);
        switch (choice) {
            case 1 -> recommendFromHistory(customer, catalog);
            case 2 -> recommendUnexploredPopular(customer, catalog);
            case 3 -> recommendByGenreAndType(catalog, scanner);
            default -> { }
        }
    }

    // 1. First-Time Customer Survey
    private void handleFirstTimeCustomer(LibraryItem[] catalog, Scanner scanner) {
        System.out.println("\nWelcome! Since this is your first visit, let's find something you'll enjoy.");
        recommendByGenreAndType(catalog, scanner);
    }

    private void recommendByGenreAndType(LibraryItem[] catalog, Scanner scanner) {
        Set<String> genres = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        Set<String> mediaTypes = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (LibraryItem item : catalog) {
            if (item != null) {
                genres.add(item.getGenre());
                mediaTypes.add(getMediaTypeName(item));
            }
        }

        if (genres.isEmpty() || mediaTypes.isEmpty()) {
            System.out.println("No genres or media types are available in the catalog.");
            return;
        }

        System.out.println("Available genres: " + String.join(", ", genres));
        String preferredGenre = readValidatedOption(scanner, "Choose a genre: ", "genre", genres);
        if (preferredGenre == null) {
            return;
        }

        System.out.println("Available media types: " + String.join(", ", mediaTypes));
        String preferredType = readValidatedOption(scanner, "Choose a media type: ", "media type", mediaTypes);
        if (preferredType == null) {
            return;
        }

        System.out.println("\n--- Recommendations for " + preferredGenre + " " + preferredType + " ---");
        boolean found = false;

        for (LibraryItem item : catalog) {
            if (item == null || item.isCheckedOut()) continue;

            boolean genreMatch = item.getGenre().equalsIgnoreCase(preferredGenre);
            boolean typeMatch = getMediaTypeName(item).equalsIgnoreCase(preferredType);

            if (genreMatch && typeMatch) {
                System.out.println("- " + item);
                found = true;
            }
        }

        if (!found) {
            System.out.println("No available " + preferredGenre + " " + preferredType + " items right now.");
        }
    }

    private String readValidatedOption(Scanner scanner, String prompt, String optionType, Set<String> options) {
        while (true) {
            System.out.print(prompt);
            System.out.flush();
            if (!scanner.hasNextLine()) {
                return null;
            }

            String input = scanner.nextLine().trim();
            for (String option : options) {
                if (option.equalsIgnoreCase(input)) {
                    return option;
                }
            }

            System.out.println("Invalid " + optionType + ". Choose one of: " + String.join(", ", options) + ".");
        }
    }

    private int readIntegerChoice(Scanner scanner, String prompt, int minimum, int maximum) {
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

    private String getMediaTypeName(LibraryItem item) {
        return switch (item.getClass().getSimpleName()) {
            case "DVDMovie" -> "DVD";
            case "VideoGame" -> "Video Game";
            default -> item.getClass().getSimpleName();
        };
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

}