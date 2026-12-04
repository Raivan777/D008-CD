import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class PenyimpananData {
    private String folder;

    public PenyimpananData(String folder) {
        this.folder = folder;
        try {
            Files.createDirectories(Paths.get(folder));
        } catch (IOException e) {
            System.err.println("Gagal membuat direktori penyimpanan: " + e.getMessage());
        }
    }

    public void simpan(String namaBerkas, List<String> baris) {
        Path path = Paths.get(folder, namaBerkas);
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, baris, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Gagal menyimpan berkas " + namaBerkas + ": " + e.getMessage());
        }
    }

    public List<String> muat(String namaBerkas) {
        Path path = Paths.get(folder, namaBerkas);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }
        try {
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Gagal memuat berkas " + namaBerkas + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public boolean berkasAda(String namaBerkas) {
        return Files.exists(Paths.get(folder, namaBerkas));
    }
}