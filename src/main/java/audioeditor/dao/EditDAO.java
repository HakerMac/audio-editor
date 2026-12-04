package audioeditor.dao;

import audioeditor.db.Database;
import audioeditor.model.AudioEdit;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class EditDAO {
    private Database database;

    public EditDAO(Database database) {
        this.database = database;
    }

    // новая строка истории и новый путь к файлу трека
    public void saveVersion(int trackId, String type, String parameters, String path, int duration)
            throws SQLException {
        String editSql = "INSERT INTO audio_edits (track_id, edit_type, parameters, result_path) VALUES (?, ?, ?, ?)";
        String trackSql = "UPDATE tracks SET file_path = ?, duration_sec = ? WHERE id = ?";

        try (Connection cn = database.getConnection()) {
            cn.setAutoCommit(false);
            try (PreparedStatement editPs = cn.prepareStatement(editSql);
                 PreparedStatement trackPs = cn.prepareStatement(trackSql)) {
                editPs.setInt(1, trackId);
                editPs.setString(2, type);
                editPs.setString(3, parameters);
                editPs.setString(4, path);
                editPs.executeUpdate();

                trackPs.setString(1, path);
                trackPs.setInt(2, duration);
                trackPs.setInt(3, trackId);
                trackPs.executeUpdate();
                cn.commit();
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public ArrayList<AudioEdit> findByTrack(int trackId) throws SQLException {
        String sql = "SELECT * FROM audio_edits WHERE track_id = ? ORDER BY id DESC";
        ArrayList<AudioEdit> list = new ArrayList<>();
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, trackId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readEdit(rs));
                }
            }
        }
        return list;
    }

    public AudioEdit findById(int id, int trackId) throws SQLException {
        String sql = "SELECT * FROM audio_edits WHERE id = ? AND track_id = ?";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, trackId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readEdit(rs);
                }
                return null;
            }
        }
    }

    private AudioEdit readEdit(ResultSet rs) throws SQLException {
        return new AudioEdit(rs.getInt("id"), rs.getString("edit_type"), rs.getString("parameters"),
                rs.getString("result_path"), rs.getObject("created_at", LocalDateTime.class));
    }
}
