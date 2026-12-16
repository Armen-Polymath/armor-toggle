package io.github.armenpolymath.armortoggle;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.Strictness;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class ConfigFile {
    private static final Logger LOG = LoggerFactory.getLogger("armor_toggle");
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().setStrictness(Strictness.STRICT).create();
    private final Path path;
    private boolean writable = true;

    ConfigFile(Path path) {
        this.path = path;
    }

    Visibility load() {
        try {
            if (Files.notExists(path)) {
                save(Visibility.DEFAULT);
                return Visibility.DEFAULT;
            }

            String content = Files.readString(path);
            try {
                Visibility value = JSON.fromJson(content, Visibility.class);
                if (value != null) return value;
            } catch (RuntimeException e) {
                // Gson also wraps record validation failures in a plain RuntimeException.
            }

            Path backup = Files.createTempFile(path.getParent(), "armor_toggle-invalid-", ".json");
            Files.copy(path, backup, StandardCopyOption.REPLACE_EXISTING);
            LOG.warn("Invalid Armor Toggle settings. Saved the original to {}", backup);
            save(Visibility.DEFAULT);
        } catch (IOException e) {
            writable = false;
            LOG.warn("Cannot read or back up {}. Changes will only last for this session.", path, e);
        }
        return Visibility.DEFAULT;
    }

    void save(Visibility settings) {
        if (!writable) return;
        try {
            Files.createDirectories(path.getParent());
            Path temp = Files.createTempFile(path.getParent(), "armor_toggle-", ".tmp");
            try {
                Files.writeString(temp, JSON.toJson(settings) + "\n");
                try {
                    Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
        } catch (IOException e) {
            writable = false;
            LOG.warn("Cannot save {}. Changes will only last for this session.", path, e);
        }
    }
}
