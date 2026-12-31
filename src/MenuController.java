import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class MenuController {
    private final LibraryService svc; private final Scanner in = new Scanner(System.in, "UTF-8");
    public MenuController(LibraryService svc) { this.svc = svc; }

    private String ask(String s) { System.out.print(s); return in.hasNextLine() ? in.nextLine().trim() : "9"; }
    private int askInt(String s) {
        while (true) {
            try { return Integer.parseInt(ask(s)); } catch (NumberFormatException e) { System.out.println("Hata: Sayı giriniz."); }
        }
    }
    private String askText(String s) {
        while (true) {
            String v = ask(s);
            if (!v.isEmpty() && !v.contains(";")) return v;
            System.out.println("Hata: Boş olamaz ve ';' içeremez.");
        }
    }

    public void run() {
        while (true) {
            System.out.println("\n########################################");
            System.out.println("#       KÜTÜPHANE YÖNETİM SİSTEMİ      #");
            System.out.println("########################################");
            System.out.println("1 - Kitap Ekle\n2 - Kitap Listele\n3 - Üye Ekle\n4 - Üye Listele\n5 - Ödünç Ver\n6 - Ödünçleri Listele\n7 - Kitap İade Al\n8 - Ceza Öde\n9 - Çıkış");
            String c = ask("Seçiminiz: ");
            switch (c) {
                case "1": addBook(); break;
                case "2": listBooks(); break;
                case "3": addMember(); break;
                case "4": listMembers(); break;
                case "5": lend(); break;
                case "6": listLoans(); break;
                case "7": returnBook(); break;
                case "8": payFine(); break;
                case "9": System.out.println("Çıkılıyor..."); return;
                default: System.out.println("Hata: Geçersiz seçim (1-9).");
            }
        }
    }

    private void addBook() {
        System.out.println("\n===== KİTAP EKLE =====");
        String ad = askText("Kitap adı : "), yazar = askText("Yazar     : "), kat = askText("Kategori  : ");
        int adet; while ((adet = askInt("Adet      : ")) <= 0) System.out.println("Hata: Adet pozitif bir sayı olmalıdır!");
        double fiyat; while ((fiyat = askInt("Fiyat (TL): ")) <= 0) System.out.println("Hata: Fiyat pozitif olmalıdır!");
        Book b = svc.addBook(ad, yazar, kat, adet, fiyat);
        System.out.println("Kitap başarıyla eklendi. ID: " + b.getId());
    }
    private void listBooks() {
        System.out.println("\n===== KİTAP LİSTELE =====");
        if (svc.getBooks().isEmpty()) { System.out.println("Kayıtlı kitap yok."); return; }
        System.out.printf("%-5s| %-22s| %-18s| %-12s| %-5s| %s%n", "ID", "Kitap Adı", "Yazar", "Kategori", "Adet", "Fiyat");
        for (Book b : svc.getBooks())
            System.out.printf("%-5d| %-22s| %-18s| %-12s| %-5d| %.0f TL%n", b.getId(), b.getAd(), b.getYazar(), b.getKategori(), b.getAdet(), b.getFiyat());
        System.out.println("Toplam kitap: " + svc.getBooks().size());
    }
    private void addMember() {
        System.out.println("\n===== ÜYE EKLE =====");
        Member m = svc.addMember(askText("Ad     : "), askText("Soyad  : "), askText("Telefon: "));
        System.out.println("Üye başarıyla eklendi. ID: " + m.getId());
    }
    private void listMembers() {
        System.out.println("\n===== ÜYE LİSTELE =====");
        if (svc.getMembers().isEmpty()) { System.out.println("Kayıtlı üye yok."); return; }
        System.out.printf("%-5s| %-12s| %-12s| %-13s| %s%n", "ID", "Ad", "Soyad", "Telefon", "Engel Bitiş");
        for (Member m : svc.getMembers())
            System.out.printf("%-5d| %-12s| %-12s| %-13s| %s%n", m.getId(), m.getAd(), m.getSoyad(), m.getTelefon(), m.getEngelBitis() == null ? "-" : m.getEngelBitis());
        System.out.println("Toplam üye: " + svc.getMembers().size());
    }
    private void lend() {
        System.out.println("\n===== ÖDÜNÇ VER =====");
        int mid = askInt("Üye ID girin: ");
        Member m = svc.findMember(mid);
        if (m == null) { System.out.println("Hata: Üye bulunamadı."); return; }
        System.out.println("Üye: " + m.getAd() + " " + m.getSoyad() + " (aktif: " + svc.activeCount(mid) + "/" + LibraryService.MAX_BOOKS + ")");
        int bid = askInt("Kitap ID girin: ");
        String err = svc.lend(mid, bid, LocalDate.now());
        if (err != null) { System.out.println("Hata: " + err); return; }
        Loan l = svc.getLastLoan();
        System.out.println("Ödünç tarihi : " + l.getLoanDate() + "\nSon teslim   : " + l.getDueDate() + "\nÖDÜNÇ VERİLDİ. Ödünç ID: " + l.getId());
    }
    private void listLoans() {
        System.out.println("\n===== ÖDÜNÇLERİ LİSTELE =====");
        if (svc.getLoans().isEmpty()) { System.out.println("Ödünç kaydı yok."); return; }
        System.out.printf("%-4s| %-7s| %-8s| %-12s| %-12s| %-6s| %-9s| %s%n", "ID", "Üye ID", "Kitap ID", "Ödünç", "Son Teslim", "Durum", "Ceza", "Ceza Durumu");
        for (Loan l : svc.getLoans())
            System.out.printf("%-4d| %-7d| %-8d| %-12s| %-12s| %-6s| %-9.0f| %s%n", l.getId(), l.getMemberId(), l.getBookId(), l.getLoanDate(), l.getDueDate(), l.getStatus(), l.getFineAmount(), l.getFineStatus());
    }
    private void returnBook() {
        System.out.println("\n===== KİTAP İADE AL =====");
        List<Loan> act = svc.getLoans().stream().filter(l -> l.getStatus().equals(LibraryService.AKTIF)).collect(Collectors.toList());
        if (act.isEmpty()) { System.out.println("Aktif ödünç yok."); return; }
        System.out.println("Aktif ödünçler:");
        for (Loan l : act) System.out.println(l.getId() + " | Üye " + l.getMemberId() + " | Kitap " + l.getBookId() + " | Son teslim: " + l.getDueDate());
        int id = askInt("Ödünç ID girin: ");
        String h = ask("Kitap hasarlı veya değiştirilmiş mi? (E/H): ");
        LibraryService.ReturnResult r = svc.returnBook(id, h.equalsIgnoreCase("E"), LocalDate.now());
        if (r.error != null) { System.out.println("Hata: " + r.error); return; }
        System.out.println("Gecikme : " + r.lateDays + " gün (" + r.lateWeeks + " başlayan hafta)");
        if (r.damaged) System.out.println("Hasar bedeli: " + String.format("%.0f", r.damageFee) + " TL (üye 1 ay engellendi)");
        System.out.println("Ceza    : " + String.format("%.0f", r.fine) + " TL\nİADE BAŞARILI!");
    }
    private void payFine() {
        System.out.println("\n===== CEZA ÖDE =====");
        List<Loan> u = svc.allUnpaidFines();
        if (u.isEmpty()) { System.out.println("Ödenmemiş ceza yok."); return; }
        System.out.println("Ödenmemiş cezalar:");
        for (Loan l : u) System.out.println("Ödünç " + l.getId() + " | Üye " + l.getMemberId() + " | " + String.format("%.0f", l.getFineAmount()) + " TL");
        int id = askInt("Ödünç ID girin: ");
        Loan l = svc.findLoan(id);
        if (l == null || !l.getFineStatus().equals(LibraryService.ODENMEDI)) { System.out.println("Hata: Ödenmemiş ceza kaydı bulunamadı."); return; }
        String o = ask("Ödenecek tutar: " + String.format("%.0f", l.getFineAmount()) + " TL. Onaylıyor musunuz? (E/H): ");
        if (!o.equalsIgnoreCase("E")) { System.out.println("İşlem iptal edildi."); return; }
        svc.payFine(id);
        System.out.println("ÖDEME ALINDI! Ceza durumu: ÖDENDİ");
    }
}