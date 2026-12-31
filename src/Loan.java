import java.time.LocalDate;
public class Loan {
    private int id, memberId, bookId; private LocalDate loanDate, dueDate, returnDate;
    private String status; private double fineAmount; private String fineStatus;
    public Loan(int id, int memberId, int bookId, LocalDate loanDate, LocalDate dueDate, LocalDate returnDate,
                String status, double fineAmount, String fineStatus) {
        this.id = id; this.memberId = memberId; this.bookId = bookId; this.loanDate = loanDate; this.dueDate = dueDate;
        this.returnDate = returnDate; this.status = status; this.fineAmount = fineAmount; this.fineStatus = fineStatus;
    }
    public int getId() { return id; }
    public int getMemberId() { return memberId; }
    public int getBookId() { return bookId; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate d) { this.returnDate = d; }
    public String getStatus() { return status; }
    public void setStatus(String s) { this.status = s; }
    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double f) { this.fineAmount = f; }
    public String getFineStatus() { return fineStatus; }
    public void setFineStatus(String s) { this.fineStatus = s; }
    public String toFileLine() {
        return id + ";" + memberId + ";" + bookId + ";" + loanDate + ";" + dueDate + ";"
                + (returnDate == null ? "" : returnDate) + ";" + status + ";" + fineAmount + ";" + fineStatus;
    }
    public static Loan fromFileLine(String l) {
        String[] p = l.split(";", -1);
        return new Loan(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]),
                LocalDate.parse(p[3]), LocalDate.parse(p[4]), p[5].isEmpty() ? null : LocalDate.parse(p[5]),
                p[6], Double.parseDouble(p[7]), p[8]);
    }
}