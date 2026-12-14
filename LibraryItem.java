import java.time.LocalDate;

public class LibraryItem {
    private String title;
    private String genre;
    private int borrowCount;
    private boolean isCheckedOut;
    private LocalDate dueDate;
    private LocalDate availabilityDate;

    public LibraryItem(String title, String genre, int borrowCount) {
        this.title = title;
        this.genre = genre;
        this.borrowCount = borrowCount;
        this.isCheckedOut = false;
    }

    public void checkOut() {
        if (!isCheckedOut) {
            int loanPeriodDays = getLoanPeriodDays();
            isCheckedOut = true;
            borrowCount++;
            dueDate = LocalDate.now().plusDays(loanPeriodDays);
            availabilityDate = null;
        }
    }

    void markUnavailable() {
        if (!isCheckedOut) {
            availabilityDate = LocalDate.now().plusDays(getLoanPeriodDays());
            isCheckedOut = true;
            borrowCount++;
        }
    }

    public void returnItem() {
        isCheckedOut = false;
        dueDate = null;
        availabilityDate = null;
    }

    private int getLoanPeriodDays() {
        return borrowCount >= 50 ? 7 : 14;
    }

    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getBorrowCount() { return borrowCount; }
    public boolean isCheckedOut() { return isCheckedOut; }
    public LocalDate getDueDate() { return dueDate; }

    @Override
    public String toString() {
        String status = isCheckedOut ? "Checked Out" : "Available";
        String dateInfo = dueDate != null
                ? " | Due " + dueDate
                : availabilityDate != null ? " | Available on " + availabilityDate : "";
        return title + " [" + genre + "] (" + status + dateInfo + " | Borrowed " + borrowCount + " times)";
    }
}