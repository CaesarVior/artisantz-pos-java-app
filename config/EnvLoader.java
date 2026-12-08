package config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class EnvLoader {

    private final Path envPath;
    private Map<String, String> cache;

    public EnvLoader(Path envPath) {
        this.envPath = envPath;
    }

    public Map<String, String> load() {
        if (cache != null) {
            return cache;
        }
        if (!Files.exists(envPath)) {
            throw new IllegalStateException(
                    "File .env tidak ditemukan. Salin .env.example menjadi .env terlebih dahulu.");
        }

        Map<String, String> values = new HashMap<>();
        try {
            for (String rawLine : Files.readAllLines(envPath)) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String val = stripQuotes(line.substring(eq + 1).trim());
                values.put(key, val);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca file .env: " + e.getMessage(), e);
        }

        cache = Collections.unmodifiableMap(values);
        return cache;
    }

    public String require(String key) {
        String value = load().get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Konfigurasi '" + key + "' belum diisi di file .env");
        }
        return value;
    }

    public String getOrDefault(String key, String defaultValue) {
        return load().getOrDefault(key, defaultValue);
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2 &&
                ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
