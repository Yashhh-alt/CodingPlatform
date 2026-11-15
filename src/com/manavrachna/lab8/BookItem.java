package com.manavrachna.lab8;

/**
 * Domain entity representing a physical book asset in the
 * Manav Rachna University Central Library catalog repository.
 */
public class BookItem {

    private final String isbn;
    private final String title;
    private final String author;
    private final String edition;
    private final int totalCopies;
    private final int availableCopies;
    private final String shelfLocation;
    private final String callNumber;
    private final String nextDueDate;

    public BookItem(String isbn, String title, String author, String edition,
                    int totalCopies, int availableCopies, String shelfLocation,
                    String callNumber, String nextDueDate) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.edition = edition;
        this.totalCopies = totalCopies;
        this.availableCopies = availableCopies;
        this.shelfLocation = shelfLocation;
        this.callNumber = callNumber;
        this.nextDueDate = nextDueDate;
    }

    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getEdition() { return edition; }
    public int getTotalCopies() { return totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public String getShelfLocation() { return shelfLocation; }
    public String getCallNumber() { return callNumber; }
    public String getNextDueDate() { return nextDueDate; }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public String formatCard() {
        StringBuilder sb = new StringBuilder();
        sb.append("+--------------------------------------------------------------------+\n");
        sb.append("|                MRU CENTRAL LIBRARY - CATALOG SEARCH                |\n");
        sb.append("+--------------------------------------------------------------------+\n");

        if (isAvailable()) {
            sb.append("| Status           : AVAILABLE (Ready for Circulation)               |\n");
            sb.append(String.format("| Title            : %-47s |\n", title + " (" + edition + " Ed.)"));
            sb.append(String.format("| Author           : %-47s |\n", author));
            sb.append(String.format("| ISBN             : %-47s |\n", isbn));
            sb.append(String.format("| Call Number      : %-47s |\n", callNumber));
            sb.append(String.format("| Shelf Location   : %-47s |\n", shelfLocation));
            sb.append(String.format("| Inventory Count  : %d available of %d total copies%-21s |\n",
                    availableCopies, totalCopies, ""));
            sb.append("| Borrowing Period : 14 Days for Undergraduate Students              |\n");
        } else {
            sb.append("| Status           : CURRENTLY CHECKED OUT (0 Copies Available)      |\n");
            sb.append(String.format("| Title            : %-47s |\n", title + " (" + edition + " Edition)"));
            sb.append(String.format("| Author           : %-47s |\n", author));
            sb.append(String.format("| ISBN             : %-47s |\n", isbn));
            sb.append(String.format("| Total Copies     : %d (All %d copies currently on loan)%-17s |\n",
                    totalCopies, totalCopies, ""));
            sb.append(String.format("| Next Due Date    : %-47s |\n", (nextDueDate != null ? nextDueDate : "TBD")));
            sb.append("| Action Available : You may place a reservation hold at Counter 2.  |\n");
        }

        sb.append("+--------------------------------------------------------------------+");
        return sb.toString();
    }
}
