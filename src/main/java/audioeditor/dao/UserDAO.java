package audioeditor.dao;

import audioeditor.db.Database;
import audioeditor.model.User;

import java.sql.*;

public class UserDAO {
    private Database database;

    public UserDAO(Database database) {
        this.database = database;
    }

    // возвращает id нового пользователя
    public int add(String email, String passwordHash, String username) throws SQLException {
        String sql = "INSERT INTO users (email, password_hash, username) VALUES (?, ?, ?)";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            ps.setString(3, username);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, password_hash, username FROM users WHERE email = ?";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("password_hash"), rs.getString("username"));
                }
                return null;
            }
        }
    }
}
