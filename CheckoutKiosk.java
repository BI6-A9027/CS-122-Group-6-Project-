 import java.util.Scanner;

public class CheckoutKiosk {
    private final LibraryItem[] catalog;
    private final RecommendationEngine recommendationEngine;

    public CheckoutKiosk(LibraryItem[] catalog) {
        this.catalog = catalog;
        this.recommendationEngine = new RecommendationEngine();
    }

    void startSession(Customer customer, Scanner scanner) {
        boolean active = true;

        while (active) {
            System.out.println("\n==========================================");
            System.out.println("   LIBRARY & MEDIA SELF-SERVICE KIOSK");
            System.out.println("   Patron: " + customer.getName());
            System.out.println("==========================================");
            System.out.println("1. View Full Catalog");
            System.out.println("2. Check Out an Item");
            System.out.println("3. Return an Item");
            System.out.println("4. Get Recommendations");
            System.out.println("5. Exit Kiosk");
            System.out.print("Select an option (1-5): ");

            int choice = -1;
            while (true) {
                try {
                    choice = scanner.nextInt();
                    scanner.nextLine(); // Clear newline
                    break;
                } catch (java.util.InputMismatchException e) {
                    System.out.print("Invalid input. Please enter a number (1-5): ");
                    scanner.nextLine(); // Clear invalid input
                }
            }

            switch (choice) {
                case 1 -> displayCatalog(scanner);
                case 2 -> handleCheckout(customer, scanner);
                case 3 -> handleReturn(scanner);
                case 4 -> recommendationEngine.runRecommendations(customer, catalog, scanner);
                case 5 -> {
                    System.out.println("Thank you for using the Library Kiosk, " + customer.getName() + "!");
                    active = false;
                }
                default -> System.out.println("Invalid option. Please enter 1-5.");
            }
        }
    }

    /**
     * Displays the full library catalog to the user.
     */
    public void displayCatalog(Scanner scanner) {
        System.out.println("\n--- Library Master Catalog ---");
        // Display all items in the catalog
        for (int i = 0; i < catalog.length; i++) {
            if (catalog[i] != null) {
                System.out.println((i + 1) + ". " + catalog[i].getTitle());
            }
        }
    }

    /**
     * Prompts the user to select an item and processes the checkout if valid.
     */
    private void handleCheckout(Customer customer, Scanner scanner) {
        displayCatalog(scanner);
        System.out.print("\nEnter the item number to check out (or 0 to cancel): ");
        int itemNum = scanner.nextInt();
        scanner.nextLine();

        if (itemNum == 0) return;

        if (itemNum < 1 || itemNum > catalog.length || catalog[itemNum - 1] == null) {
            System.out.println("Invalid item number.");
            return;
        }

        LibraryItem selected = catalog[itemNum - 1];
        selected.checkOut();
        customer.addToHistory(selected);
    }

    /**
     * Handles the return process for a library item.
     */
    private void handleReturn(Scanner scanner) {
        displayCatalog(scanner);
        System.out.print("\nEnter the item number to return (or 0 to cancel): ");
        int itemNum = scanner.nextInt();
        scanner.nextLine();

        if (itemNum == 0) return;

        if (itemNum < 1 || itemNum > catalog.length || catalog[itemNum - 1] == null) {
            System.out.println("Invalid item number.");
            return;
        }

        LibraryItem selected = catalog[itemNum - 1];
        selected.returnItem();
        System.out.println("Returned \"" + selected.getTitle() + "\". Thank you!");
    }
}