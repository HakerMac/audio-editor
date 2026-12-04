package audioeditor.config;

import audioeditor.dao.*;
import audioeditor.db.Database;
import audioeditor.service.*;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.IOException;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Collections;

// при запуске создает все объекты приложения, при остановке закрывает пул
@WebListener
public class AppListener implements ServletContextListener {
    private Database database;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        ServletContext context = event.getServletContext();
        String configFile = getSetting("AUDIO_EDITOR_CONFIG");
        String dataFolder = getSetting("AUDIO_EDITOR_DATA");
        if (configFile == null || dataFolder == null) {
            throw new IllegalStateException("Не указаны настройки, запускайте проект командой mvn clean package cargo:run");
        }

        try {
            database = new Database(new AppConfig(configFile));
            FileStorage storage = new FileStorage(dataFolder);
            FFmpegService ffmpeg = new FFmpegService();

            UserDAO userDAO = new UserDAO(database);
            TrackDAO trackDAO = new TrackDAO(database);
            CoverDAO coverDAO = new CoverDAO(database);
            EditDAO editDAO = new EditDAO(database);
            LogDAO logDAO = new LogDAO(database);

            // сервлеты берут готовые объекты из контекста
            context.setAttribute("storage", storage);
            context.setAttribute("editDAO", editDAO);
            context.setAttribute("logDAO", logDAO);
            context.setAttribute("authService", new AuthService(userDAO));
            context.setAttribute("coverService", new CoverService(coverDAO, storage));
            context.setAttribute("trackService", new TrackService(trackDAO, storage, ffmpeg));
            context.setAttribute("audioService", new AudioService(trackDAO, editDAO, storage, ffmpeg));
            context.setAttribute("exportService", new ExportService(storage, ffmpeg));

            try {
                trackDAO.unlockAll();
            } catch (SQLException e) {
                context.log("База недоступна при запуске", e);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось запустить приложение", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        try {
            if (database != null) {
                database.close();
            }
            // освобождаем драйвер MySQL
            for (Driver driver : Collections.list(DriverManager.getDrivers())) {
                DriverManager.deregisterDriver(driver);
            }
        } catch (SQLException e) {
            event.getServletContext().log("Ошибка при отключении от БД", e);
        }
        AbandonedConnectionCleanupThread.checkedShutdown();
    }

    // настройка берется из свойств Java (mvn cargo:run) или из переменной окружения (run.sh)
    private String getSetting(String name) {
        String value = System.getProperty(name);
        if (value == null) {
            value = System.getenv(name);
        }
        return value;
    }
}
