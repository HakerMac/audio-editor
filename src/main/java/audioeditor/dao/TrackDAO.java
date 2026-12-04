package audioeditor.dao;

import audioeditor.db.Database;
import audioeditor.model.Track;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

// во всех запросах пользователя проверяется user_id, чужой трек получить нельзя
public class TrackDAO {
    private static final String SEARCH =
            " WHERE user_id = ? AND (title LIKE ? OR artist LIKE ? OR album LIKE ? OR ? = '')";

    private Database database;

    public TrackDAO(Database database) {
        this.database = database;
    }

    // трек и первая запись истории сохраняются в одной транзакции
    public int add(Track track) throws SQLException {
        String trackSql = "INSERT INTO tracks (user_id, title, artist, album, genre, release_year, "
                + "duration_sec, file_path) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String editSql = "INSERT INTO audio_edits (track_id, edit_type, parameters, result_path) "
                + "VALUES (?, 'UPLOAD', 'загруженный файл', ?)";

        try (Connection cn = database.getConnection()) {
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(trackSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement editPs = cn.prepareStatement(editSql)) {
                ps.setInt(1, track.getUserId());
                ps.setString(2, track.getTitle());
                ps.setString(3, track.getArtist());
                ps.setString(4, track.getAlbum());
                ps.setString(5, track.getGenre());
                ps.setObject(6, track.getYear(), Types.INTEGER);
                ps.setInt(7, track.getDurationSec());
                ps.setString(8, track.getFilePath());
                ps.executeUpdate();

                int id;
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    id = rs.getInt(1);
                }
                editPs.setInt(1, id);
                editPs.setString(2, track.getFilePath());
                editPs.executeUpdate();

                cn.commit();
                return id;
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        }
    }

    public Track findById(int id, int userId) throws SQLException {
        String sql = "SELECT * FROM tracks WHERE id = ? AND user_id = ?";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readTrack(rs);
                }
                return null;
            }
        }
    }

    public ArrayList<Track> search(int userId, String text, int limit, int offset) throws SQLException {
        String sql = "SELECT * FROM tracks" + SEARCH + " ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?";
        ArrayList<Track> list = new ArrayList<>();
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            setSearch(ps, userId, text);
            ps.setInt(6, limit);
            ps.setInt(7, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readTrack(rs));
                }
            }
        }
        return list;
    }

    public int count(int userId, String text) throws SQLException {
        String sql = "SELECT COUNT(*) FROM tracks" + SEARCH;
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            setSearch(ps, userId, text);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public boolean updateMetadata(Track track) throws SQLException {
        String sql = "UPDATE tracks SET title = ?, artist = ?, album = ?, genre = ?, release_year = ? "
                + "WHERE id = ? AND user_id = ?";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, track.getTitle());
            ps.setString(2, track.getArtist());
            ps.setString(3, track.getAlbum());
            ps.setString(4, track.getGenre());
            ps.setObject(5, track.getYear(), Types.INTEGER);
            ps.setInt(6, track.getId());
            ps.setInt(7, track.getUserId());
            return ps.executeUpdate() > 0;
        }
    }

    // занимает трек, false - он уже обрабатывается
    public boolean lock(int id) throws SQLException {
        String sql = "UPDATE tracks SET status = 'PROCESSING' WHERE id = ? AND status <> 'PROCESSING'";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public void unlock(int id) throws SQLException {
        String sql = "UPDATE tracks SET status = 'READY' WHERE id = ?";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // если сервер выключили во время обработки
    public void unlockAll() throws SQLException {
        String sql = "UPDATE tracks SET status = 'READY' WHERE status = 'PROCESSING'";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.executeUpdate();
        }
    }

    // связанные записи удалит ON DELETE CASCADE
    public boolean delete(int id, int userId) throws SQLException {
        String sql = "DELETE FROM tracks WHERE id = ? AND user_id = ?";
        try (Connection cn = database.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }

    private void setSearch(PreparedStatement ps, int userId, String text) throws SQLException {
        // % и _ в поиске считаем обычными символами
        String value = "%" + text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
        ps.setInt(1, userId);
        ps.setString(2, value);
        ps.setString(3, value);
        ps.setString(4, value);
        ps.setString(5, text);
    }

    private Track readTrack(ResultSet rs) throws SQLException {
        Track track = new Track();
        track.setId(rs.getInt("id"));
        track.setUserId(rs.getInt("user_id"));
        track.setTitle(rs.getString("title"));
        track.setArtist(rs.getString("artist"));
        track.setAlbum(rs.getString("album"));
        track.setGenre(rs.getString("genre"));
        track.setYear(rs.getObject("release_year", Integer.class));
        track.setDurationSec(rs.getInt("duration_sec"));
        track.setFilePath(rs.getString("file_path"));
        track.setCoverPath(rs.getString("cover_path"));
        track.setStatus(rs.getString("status"));
        track.setCreatedAt(rs.getObject("created_at", LocalDateTime.class));
        return track;
    }
}
