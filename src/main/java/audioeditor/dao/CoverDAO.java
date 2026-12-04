package audioeditor.dao;

import audioeditor.db.Database;

import java.sql.*;

public class CoverDAO {
    private Database database;

    public CoverDAO(Database database) {
        this.database = database;
    }

    // запись в covers и ссылка в tracks меняются вместе
    public void save(int trackId, String path, String mimeType) throws SQLException {
        String coverSql = "INSERT INTO covers (track_id, file_path, mime_type) VALUES (?, ?, ?)";
        String trackSql = "UPDATE tracks SET cover_path = ? WHERE id = ?";

        try (Connection cn = database.getConnection()) {
            cn.setAutoCommit(false);
            try (PreparedStatement coverPs = cn.prepareStatement(coverSql);
                 PreparedStatement trackPs = cn.prepareStatement(trackSql)) {
                coverPs.setInt(1, trackId);
                coverPs.setString(2, path);
                coverPs.setString(3, mimeType);
                coverPs.executeUpdate();

                trackPs.setString(1, path);
                trackPs.setInt(2, trackId);
                trackPs.executeUpdate();
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }
}
