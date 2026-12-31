public class Book {
    private int id; private String ad, yazar, kategori; private int adet; private double fiyat;
    public Book(int id, String ad, String yazar, String kategori, int adet, double fiyat) {
        this.id = id; this.ad = ad; this.yazar = yazar; this.kategori = kategori; this.adet = adet; this.fiyat = fiyat;
    }
    public int getId() { return id; }
    public String getAd() { return ad; }
    public String getYazar() { return yazar; }
    public String getKategori() { return kategori; }
    public int getAdet() { return adet; }
    public void setAdet(int adet) { this.adet = adet; }
    public double getFiyat() { return fiyat; }
    public String toFileLine() { return id + ";" + ad + ";" + yazar + ";" + kategori + ";" + adet + ";" + fiyat; }
    public static Book fromFileLine(String l) {
        String[] p = l.split(";", -1);
        return new Book(Integer.parseInt(p[0]), p[1], p[2], p[3], Integer.parseInt(p[4]), Double.parseDouble(p[5]));
    }
}