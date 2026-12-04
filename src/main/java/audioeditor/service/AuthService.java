package audioeditor.service;

import audioeditor.dao.UserDAO;
import audioeditor.exception.AppException;
import audioeditor.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

// регистрация и вход
public class AuthService {
    private UserDAO userDAO;

    public AuthService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public User register(String email, String username, String password) throws AppException, SQLException {
        email = email.trim().toLowerCase();
        username = username.trim();

        if (email.length() > 255 || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) {
            throw new AppException("Введите правильную почту");
        }
        if (username.length() < 2 || username.length() > 50) {
            throw new AppException("Имя должно быть от 2 до 50 символов");
        }
        if (password.length() < 6) {
            throw new AppException("Пароль должен быть не короче 6 символов");
        }
        // BCrypt учитывает только первые 72 байта
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new AppException("Пароль слишком длинный");
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        try {
            int id = userDAO.add(email, hash, username);
            return new User(id, hash, username);
        } catch (SQLIntegrityConstraintViolationException e) {
            // сработало ограничение UNIQUE
            throw new AppException("Пользователь с такой почтой уже есть", e);
        }
    }

    public User login(String email, String password) throws AppException, SQLException {
        User user = userDAO.findByEmail(email.trim().toLowerCase());
        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new AppException("Неверная почта или пароль");
        }
        return user;
    }
}
