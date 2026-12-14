
public class LibraryItem {
    private String title;
    private String genre;
    private int borrowCount;
    private boolean isCheckedOut;

    public LibraryItem(String title, String genre, int borrowCount) {
        this.title = title;
        this.genre = genre;
        this.borrowCount = borrowCount;
        this.isCheckedOut = false;
    }

    public void checkOut() {
        if (!isCheckedOut) {
            isCheckedOut = true;
            borrowCount++;
        }
    }

    public void returnItem() {
        isCheckedOut = false;
    }

    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getBorrowCount() { return borrowCount; }
    public boolean isCheckedOut() { return isCheckedOut; }

    @Override
    public String toString() {
        String status = isCheckedOut ? "Checked Out" : "Available";
        return title + " [" + genre + "] (" + status + " | Borrowed " + borrowCount + " times)";
    }
}