package audioeditor.config;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

// читает настройки из файла database.properties
public class AppConfig {
    private final Properties props = new Properties();

    public AppConfig(String fileName) throws IOException {
        try (Reader reader = Files.newBufferedReader(Path.of(fileName), StandardCharsets.UTF_8)) {
            props.load(reader);
        }
    }

    public String getUrl() { return props.getProperty("db.url"); }

    public String getUser() { return props.getProperty("db.user"); }

    public String getPassword() { return props.getProperty("db.password"); }

    public int getPoolSize() {
        return Integer.parseInt(props.getProperty("db.pool.size", "10"));
    }
}
