package audioeditor.dao;

import audioeditor.db.Database;

import java.sql.*;

public class LogDAO {
    private Database database;

    public LogDAO(Database database) {
        this.database = database;
    }

    // trackId равен null, если действие не относится к существующему треку
    public void add(int userId, Integer trackId, String action, boolean success) throws SQLException {
        String sql = "INSERT INTO operations_log (user_id, track_id, action, status) VALUES (?, ?, ?, ?)";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setObject(2, trackId);
            ps.setString(3, action);
            if (success) {
                ps.setString(4, "OK");
            } else {
                ps.setString(4, "ERROR");
            }
            ps.executeUpdate();
        }
    }
}
