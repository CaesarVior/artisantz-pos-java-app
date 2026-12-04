package config;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Stream;

public class DatabaseConnection {

    private static final Path ENV_PATH = Path.of(".env");
    private static final Path LIB_DIR = Path.of("lib");
    private static Map<String, String> envCache;
    private static Driver cachedDriver;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Map<String, String> env = loadEnv();

        String host = requireEnv(env, "DB_HOST");
        String port = requireEnv(env, "DB_PORT");
        String name = requireEnv(env, "DB_NAME");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + name;

        Properties props = new Properties();
        props.setProperty("user", requireEnv(env, "DB_USER"));
        props.setProperty("password", env.getOrDefault("DB_PASS", ""));
        props.setProperty("useSSL", "false");
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("serverTimezone", "Asia/Jakarta");

        return loadMySqlDriver().connect(url, props);
    }

    private static Driver loadMySqlDriver() throws SQLException {
        if (cachedDriver != null) {
            return cachedDriver;
        }
        try {
            cachedDriver = DriverManager.getDriver("jdbc:mysql://");
            return cachedDriver;
        } catch (SQLException ignored) {
            // Driver belum ada di classpath, muat langsung dari folder lib/
        }

        try {
            Path jarPath = findMySqlJar();
            URLClassLoader loader = new URLClassLoader(
                new URL[]{jarPath.toUri().toURL()},
                DatabaseConnection.class.getClassLoader()
            );
            Class<?> driverClass = Class.forName("com.mysql.cj.jdbc.Driver", true, loader);
            cachedDriver = (Driver) driverClass.getDeclaredConstructor().newInstance();
            return cachedDriver;
        } catch (Exception e) {
            throw new SQLException("Driver MySQL tidak ditemukan di classpath maupun folder lib/: " + e.getMessage(), e);
        }
    }

    private static Path findMySqlJar() throws IOException {
        if (!Files.isDirectory(LIB_DIR)) {
            throw new IOException("Folder 'lib' tidak ditemukan.");
        }
        try (Stream<Path> files = Files.list(LIB_DIR)) {
            return files
                .filter(p -> p.getFileName().toString().startsWith("mysql-connector-")
                          && p.getFileName().toString().endsWith(".jar"))
                .findFirst()
                .orElseThrow(() -> new IOException("File mysql-connector-*.jar tidak ditemukan di folder lib/"));
        }
    }

    private static Map<String, String> loadEnv() {
        if (envCache != null) {
            return envCache;
        }
        if (!Files.exists(ENV_PATH)) {
            throw new IllegalStateException(
                    "File .env tidak ditemukan. Salin .env.example menjadi .env terlebih dahulu.");
        }

        Map<String, String> values = new HashMap<>();
        try {
            for (String rawLine : Files.readAllLines(ENV_PATH)) {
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

        envCache = values;
        return envCache;
    }

    private static String requireEnv(Map<String, String> env, String key) {
        String value = env.get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Konfigurasi '" + key + "' belum diisi di file .env");
        }
        return value;
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2 &&
                ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + conn.getCatalog());
        } catch (Exception e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
            System.exit(1);
        }
    }
}
