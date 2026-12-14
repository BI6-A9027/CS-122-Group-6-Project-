import java.time.LocalDate;

public class LibraryItem {
    private String title;
    private String genre;
    private int borrowCount;
    private boolean isCheckedOut;
    private LocalDate dueDate;

    public LibraryItem(String title, String genre, int borrowCount) {
        this.title = title;
        this.genre = genre;
        this.borrowCount = borrowCount;
        this.isCheckedOut = false;
    }

    public void checkOut() {
        if (!isCheckedOut) {
            int loanPeriodDays = borrowCount >= 50 ? 7 : 14;
            isCheckedOut = true;
            borrowCount++;
            dueDate = LocalDate.now().plusDays(loanPeriodDays);
        }
    }

    public void returnItem() {
        isCheckedOut = false;
        dueDate = null;
    }

    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getBorrowCount() { return borrowCount; }
    public boolean isCheckedOut() { return isCheckedOut; }
    public LocalDate getDueDate() { return dueDate; }

    @Override
    public String toString() {
        String status = isCheckedOut ? "Checked Out" : "Available";
        String due = isCheckedOut ? " | Due " + dueDate : "";
        return title + " [" + genre + "] (" + status + due + " | Borrowed " + borrowCount + " times)";
    }
}