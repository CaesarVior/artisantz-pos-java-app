package config;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.stream.Stream;

public class DatabaseConnection implements ConnectionProvider {

    private static final Path DEFAULT_ENV_PATH = Path.of(".env");
    private static final Path DEFAULT_LIB_DIR = Path.of("lib");

    private final EnvLoader envLoader;
    private final Path libDir;
    private Driver cachedDriver;

    public DatabaseConnection() {
        this(new EnvLoader(DEFAULT_ENV_PATH), DEFAULT_LIB_DIR);
    }

    public DatabaseConnection(EnvLoader envLoader, Path libDir) {
        this.envLoader = envLoader;
        this.libDir = libDir;
    }

    @Override
    public Connection getConnection() throws SQLException {
        String host = envLoader.require("DB_HOST");
        String port = envLoader.require("DB_PORT");
        String name = envLoader.require("DB_NAME");
        String url = "jdbc:mysql://" + host + ":" + port + "/" + name;

        Properties props = new Properties();
        props.setProperty("user", envLoader.require("DB_USER"));
        props.setProperty("password", envLoader.getOrDefault("DB_PASS", ""));
        props.setProperty("useSSL", "false");
        props.setProperty("allowPublicKeyRetrieval", "true");
        props.setProperty("serverTimezone", "Asia/Jakarta");

        return loadMySqlDriver().connect(url, props);
    }

    private Driver loadMySqlDriver() throws SQLException {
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
                    new URL[] { jarPath.toUri().toURL() },
                    DatabaseConnection.class.getClassLoader());
            Class<?> driverClass = Class.forName("com.mysql.cj.jdbc.Driver", true, loader);
            cachedDriver = (Driver) driverClass.getDeclaredConstructor().newInstance();
            return cachedDriver;
        } catch (Exception e) {
            throw new SQLException("Driver MySQL tidak ditemukan di classpath maupun folder lib/: " + e.getMessage(), e);
        }
    }

    private Path findMySqlJar() throws IOException {
        if (!Files.isDirectory(libDir)) {
            throw new IOException("Folder 'lib' tidak ditemukan.");
        }
        try (Stream<Path> files = Files.list(libDir)) {
            return files
                    .filter(p -> p.getFileName().toString().startsWith("mysql-connector-")
                            && p.getFileName().toString().endsWith(".jar"))
                    .findFirst()
                    .orElseThrow(() -> new IOException("File mysql-connector-*.jar tidak ditemukan di folder lib/"));
        }
    }

    public static void main(String[] args) {
        ConnectionProvider provider = new DatabaseConnection();
        try (Connection conn = provider.getConnection()) {
            System.out.println("Koneksi berhasil ke database: " + conn.getCatalog());
        } catch (Exception e) {
            System.err.println("Koneksi gagal: " + e.getMessage());
            System.exit(1);
        }
    }
}
