import java.time.LocalDate;
public class Member {
    private int id; private String ad, soyad, telefon; private LocalDate engelBitis;
    public Member(int id, String ad, String soyad, String telefon, LocalDate engelBitis) {
        this.id = id; this.ad = ad; this.soyad = soyad; this.telefon = telefon; this.engelBitis = engelBitis;
    }
    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getTelefon() { return telefon; }
    public LocalDate getEngelBitis() { return engelBitis; }
    public void setEngelBitis(LocalDate d) { this.engelBitis = d; }
    public boolean engelliMi(LocalDate bugun) { return engelBitis != null && bugun.isBefore(engelBitis); }
    public String toFileLine() { return id + ";" + ad + ";" + soyad + ";" + telefon + ";" + (engelBitis == null ? "" : engelBitis); }
    public static Member fromFileLine(String l) {
        String[] p = l.split(";", -1);
        return new Member(Integer.parseInt(p[0]), p[1], p[2], p[3], p[4].isEmpty() ? null : LocalDate.parse(p[4]));
    }
}