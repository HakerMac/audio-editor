package audioeditor.db;

import audioeditor.config.AppConfig;
import org.apache.commons.dbcp2.BasicDataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;

// пул соединений с базой данных
public class Database {
    private final BasicDataSource pool = new BasicDataSource();

    public Database(AppConfig config) {
        pool.setDriverClassName("com.mysql.cj.jdbc.Driver");
        pool.setUrl(config.getUrl());
        pool.setUsername(config.getUser());
        pool.setPassword(config.getPassword());
        pool.setMaxTotal(config.getPoolSize());
        // не ждем свободное соединение бесконечно
        pool.setMaxWait(Duration.ofSeconds(5));
    }

    // close() у этого соединения возвращает его обратно в пул
    public Connection getConnection() throws SQLException {
        return pool.getConnection();
    }

    public void close() throws SQLException {
        pool.close();
    }
}
