import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

public class FileManager {
    private final Path dir;
    public FileManager(String dir) { this.dir = Paths.get(dir); }

    private <T> List<T> read(String file, Function<String, T> parser) {
        List<T> out = new ArrayList<>();
        Path p = dir.resolve(file);
        if (!Files.exists(p)) return out;
        try {
            for (String l : Files.readAllLines(p, StandardCharsets.UTF_8))
                if (!l.trim().isEmpty()) out.add(parser.apply(l));
        } catch (IOException | RuntimeException e) {
            System.out.println("Dosya okunamadı (" + file + "): " + e.getMessage());
        }
        return out;
    }
    private void write(String file, List<String> lines) {
        try {
            Files.createDirectories(dir);
            Files.write(dir.resolve(file), lines, StandardCharsets.UTF_8);
        } catch (IOException e) { System.out.println("Dosya yazılamadı (" + file + "): " + e.getMessage()); }
    }

    public List<Book> loadBooks() { return read("books.txt", Book::fromFileLine); }
    public List<Member> loadMembers() { return read("members.txt", Member::fromFileLine); }
    public List<Loan> loadLoans() { return read("loans.txt", Loan::fromFileLine); }
    public void saveBooks(List<Book> l) {
        l.sort(Comparator.comparingInt(Book::getId));
        write("books.txt", l.stream().map(Book::toFileLine).collect(Collectors.toList()));
    }
    public void saveMembers(List<Member> l) { write("members.txt", l.stream().map(Member::toFileLine).collect(Collectors.toList())); }
    public void saveLoans(List<Loan> l) { write("loans.txt", l.stream().map(Loan::toFileLine).collect(Collectors.toList())); }
}