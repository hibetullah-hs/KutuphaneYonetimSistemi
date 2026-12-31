import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

public class LibraryService {
    public static final int LOAN_DAYS = 14, MAX_BOOKS = 3;
    public static final double FINE_PER_WEEK = 5.0;
    public static final String AKTIF = "AKTİF", IADE = "İADE", ODENMEDI = "ÖDENMEDİ", ODENDI = "ÖDENDİ", YOK = "-";

    private final FileManager fm;
    private final List<Book> books; private final List<Member> members; private final List<Loan> loans;
    private Loan lastLoan;

    public LibraryService(FileManager fm) {
        this.fm = fm; books = fm.loadBooks(); members = fm.loadMembers(); loans = fm.loadLoans();
    }
    public List<Book> getBooks() { return books; }
    public List<Member> getMembers() { return members; }
    public List<Loan> getLoans() { return loans; }
    public Loan getLastLoan() { return lastLoan; }

    private int nextBookId() { return books.stream().mapToInt(Book::getId).max().orElse(100) + 1; }
    private int nextMemberId() { return members.stream().mapToInt(Member::getId).max().orElse(0) + 1; }
    private int nextLoanId() { return loans.stream().mapToInt(Loan::getId).max().orElse(0) + 1; }

    public Book findBook(int id) { return books.stream().filter(b -> b.getId() == id).findFirst().orElse(null); }
    public Member findMember(int id) { return members.stream().filter(m -> m.getId() == id).findFirst().orElse(null); }
    public Loan findLoan(int id) { return loans.stream().filter(l -> l.getId() == id).findFirst().orElse(null); }

    private void saveAll() { fm.saveBooks(books); fm.saveMembers(members); fm.saveLoans(loans); }

    public Book addBook(String ad, String yazar, String kategori, int adet, double fiyat) {
        Book b = new Book(nextBookId(), ad, yazar, kategori, adet, fiyat);
        books.add(b); fm.saveBooks(books); return b;
    }
    public Member addMember(String ad, String soyad, String telefon) {
        Member m = new Member(nextMemberId(), ad, soyad, telefon, null);
        members.add(m); fm.saveMembers(members); return m;
    }

    public long activeCount(int memberId) {
        return loans.stream().filter(l -> l.getMemberId() == memberId && l.getStatus().equals(AKTIF)).count();
    }
    public List<Loan> unpaidFines(int memberId) {
        return loans.stream().filter(l -> l.getMemberId() == memberId && l.getFineStatus().equals(ODENMEDI)).collect(Collectors.toList());
    }
    public List<Loan> allUnpaidFines() {
        return loans.stream().filter(l -> l.getFineStatus().equals(ODENMEDI)).collect(Collectors.toList());
    }

    // Hata varsa mesaj döndürür, ödünç başarılıysa null döndürür.
    public String lend(int memberId, int bookId, LocalDate today) {
        Member m = findMember(memberId);
        if (m == null) return "Üye bulunamadı.";
        Book b = findBook(bookId);
        if (b == null) return "Kitap bulunamadı.";
        if (m.engelliMi(today)) return "Üye engelli (bitiş: " + m.getEngelBitis() + "). Ödünç verilemez.";
        if (!unpaidFines(memberId).isEmpty()) return "Üyenin ödenmemiş cezası var. Önce ceza ödenmeli.";
        if (activeCount(memberId) >= MAX_BOOKS) return "Üye en fazla " + MAX_BOOKS + " kitap alabilir.";
        if (b.getAdet() <= 0) return "Kitap stokta yok.";
        b.setAdet(b.getAdet() - 1);
        lastLoan = new Loan(nextLoanId(), memberId, bookId, today, today.plusDays(LOAN_DAYS), null, AKTIF, 0, YOK);
        loans.add(lastLoan); saveAll();
        return null;
    }

    public static int lateDays(Loan l, LocalDate returned) {
        return (int) Math.max(0, ChronoUnit.DAYS.between(l.getDueDate(), returned));
    }
    public static int lateWeeks(int days) { return (days + 6) / 7; } // başlayan hafta

    public static class ReturnResult {
        public String error; public int lateDays, lateWeeks; public double fine; public boolean damaged; public double damageFee;
    }
    public ReturnResult returnBook(int loanId, boolean damaged, LocalDate today) {
        ReturnResult r = new ReturnResult();
        Loan l = findLoan(loanId);
        if (l == null) { r.error = "Ödünç kaydı bulunamadı."; return r; }
        if (!l.getStatus().equals(AKTIF)) { r.error = "Bu kitap zaten iade edilmiş."; return r; }
        Book b = findBook(l.getBookId()); Member m = findMember(l.getMemberId());
        r.lateDays = lateDays(l, today); r.lateWeeks = lateWeeks(r.lateDays);
        r.fine = r.lateWeeks * FINE_PER_WEEK;
        r.damaged = damaged;
        if (damaged && b != null) {
            r.damageFee = b.getFiyat(); r.fine += r.damageFee;
            if (m != null) m.setEngelBitis(today.plusMonths(1));
        }
        l.setReturnDate(today); l.setStatus(IADE);
        l.setFineAmount(r.fine); l.setFineStatus(r.fine > 0 ? ODENMEDI : YOK);
        if (b != null) b.setAdet(b.getAdet() + (damaged ? 0 : 1));
        saveAll();
        return r;
    }

    public String payFine(int loanId) {
        Loan l = findLoan(loanId);
        if (l == null || !l.getFineStatus().equals(ODENMEDI)) return "Ödenmemiş ceza kaydı bulunamadı.";
        l.setFineStatus(ODENDI); fm.saveLoans(loans); return null;
    }
}