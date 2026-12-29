package fr.gl2.lumen.model;

import java.io.*;
import java.nio.file.*;
import java.util.Optional;
import java.util.Properties;

/**
 * Small local save file; persistence is separate from game rules.
 */
public final class SaveStore {
    private final Path file;

    public SaveStore(Path file) {
        this.file = file;
    }

    public Optional<GameModel.SaveData> load() throws IOException {
        if (!Files.exists(file)) return Optional.empty();
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IllegalArgumentException ex) {
            throw new IOException("Malformed save properties", ex);
        }
        try {
            GameModel.SaveData s = new GameModel.SaveData(Integer.parseInt(p.getProperty("room")),
                    Double.parseDouble(p.getProperty("x")), Double.parseDouble(p.getProperty("y")),
                    Integer.parseInt(p.getProperty("hp")), Integer.parseInt(p.getProperty("tea")), flag(p, "teaCollected"),
                    flag(p, "key"), flag(p, "gate"),
                    flag(p, "resolved"), flag(p, "peaceful"),
                    Integer.parseInt(p.getProperty("kindness")), Double.parseDouble(p.getProperty("elapsed")), p.getProperty("journey", ""));
            GameModel.validate(s);
            return Optional.of(s);
        } catch (RuntimeException e) {
            throw new IOException("Invalid save file", e);
        }
    }

    private static boolean flag(Properties p, String key) throws IOException {
        String value = p.getProperty(key);
        if ("true".equals(value)) return true;
        if ("false".equals(value)) return false;
        throw new IOException("Missing or invalid flag: " + key);
    }

    public void save(GameModel.SaveData s) throws IOException {
        GameModel.validate(s);
        Properties p = new Properties();
        p.setProperty("room", "" + s.room());
        p.setProperty("x", "" + s.x());
        p.setProperty("y", "" + s.y());
        p.setProperty("hp", "" + s.hp());
        p.setProperty("tea", "" + s.tea());
        p.setProperty("teaCollected", "" + s.teaCollected());
        p.setProperty("key", "" + s.key());
        p.setProperty("gate", "" + s.gate());
        p.setProperty("resolved", "" + s.resolved());
        p.setProperty("peaceful", "" + s.peaceful());
        p.setProperty("kindness", "" + s.kindness());
        p.setProperty("elapsed", "" + s.elapsed());
        p.setProperty("journey", s.journey());
        Path absolute = file.toAbsolutePath();
        Files.createDirectories(absolute.getParent());
        Path temp = Files.createTempFile(absolute.getParent(), "lumen-", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                p.store(out, "Lumen save v2");
            }
            try {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, absolute, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
