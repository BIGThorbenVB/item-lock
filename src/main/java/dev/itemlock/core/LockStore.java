package dev.itemlock.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Die gesperrten Item-IDs. Jede Änderung wird sofort auf die Festplatte geschrieben. */
public final class LockStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private final Set<String> locked = new TreeSet<>();

    public LockStore(Path file) {
        this.file = file;
    }

    /** Lädt die Datei. Eine unlesbare Datei wird als .broken gesichert statt überschrieben. */
    public void load() throws IOException {
        locked.clear();
        if (!Files.exists(file)) {
            return;
        }
        String json = Files.readString(file, StandardCharsets.UTF_8);
        try {
            Data data = GSON.fromJson(json, Data.class);
            if (data != null && data.lockedItems != null) {
                for (String id : data.lockedItems) {
                    if (id != null && !id.isBlank()) {
                        locked.add(id);
                    }
                }
            }
        } catch (RuntimeException e) {
            Path backup = file.resolveSibling(file.getFileName() + ".broken");
            Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
            throw new IOException("Konfiguration unlesbar, gesichert als " + backup, e);
        }
    }

    public void save() throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        Files.createDirectories(parent);
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Data data = new Data();
        data.lockedItems = List.copyOf(locked);
        Files.writeString(temp, GSON.toJson(data), StandardCharsets.UTF_8);
        try {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    public boolean isLocked(String id) {
        return locked.contains(id);
    }

    public void toggle(String id) {
        if (!locked.remove(id)) {
            locked.add(id);
        }
    }

    public void lock(String id) {
        locked.add(id);
    }

    public void unlockAll() {
        locked.clear();
    }

    public Set<String> lockedIds() {
        return Collections.unmodifiableSet(locked);
    }

    private static final class Data {
        List<String> lockedItems;
    }
}
