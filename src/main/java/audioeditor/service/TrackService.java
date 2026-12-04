package audioeditor.service;

import audioeditor.dao.TrackDAO;
import audioeditor.exception.AppException;
import audioeditor.model.*;

import java.io.*;
import java.sql.SQLException;
import java.time.Year;
import java.util.ArrayList;

// загрузка, библиотека, метаданные, удаление
public class TrackService {
    private static final long MAX_SIZE = 50 * 1024 * 1024;
    private static final int PAGE_SIZE = 8;
    private static final int MIN_YEAR = 1900;

    private TrackDAO trackDAO;
    private FileStorage storage;
    private FFmpegService ffmpeg;

    public TrackService(TrackDAO trackDAO, FileStorage storage, FFmpegService ffmpeg) {
        this.trackDAO = trackDAO;
        this.storage = storage;
        this.ffmpeg = ffmpeg;
    }

    // БП "Сохранение трека"
    public int upload(int userId, String fileName, long size, InputStream input)
            throws AppException, IOException, SQLException {
        int dot = fileName.lastIndexOf('.');
        String extension = fileName.substring(dot + 1).toLowerCase();
        if (dot < 0 || !extension.matches("mp3|wav|flac")) {
            throw new AppException("Неверный формат. Можно загрузить MP3, WAV или FLAC");
        }
        if (size > MAX_SIZE) {
            throw new AppException("Превышен лимит размера: файл должен быть не больше 50 МБ");
        }

        String folder = storage.createFolder();
        boolean saved = false;
        try {
            String path = storage.newFileName(folder, extension);
            storage.save(input, path);

            AudioInfo info;
            try {
                info = ffmpeg.getInfo(storage.getFile(path));
            } catch (AppException e) {
                throw new AppException("Неверный формат: файл поврежден или это не аудио", e);
            }
            // проверяем содержимое, а не только расширение
            if (!extension.equals(info.getFormat())) {
                throw new AppException("Неверный формат: содержимое файла не совпадает с расширением");
            }

            String title = readTag(info, "title", 255);
            if (title.isEmpty()) {
                title = TextUtil.limit(TextUtil.clean(fileName.substring(0, dot)), 255);
            }
            if (title.isEmpty()) {
                title = "Без названия";
            }

            Track track = new Track();
            track.setUserId(userId);
            track.setTitle(title);
            track.setArtist(readTag(info, "artist", 255));
            track.setAlbum(readTag(info, "album", 255));
            track.setGenre(readTag(info, "genre", 100));
            track.setYear(readYear(info.getTag("date")));
            track.setDurationSec((int) info.getDuration());
            track.setFilePath(path);

            int id = trackDAO.add(track);
            saved = true;
            return id;
        } finally {
            if (!saved) {
                storage.deleteFolder(folder);
            }
        }
    }

    // null, если трека нет или он чужой
    public Track findTrack(int id, int userId) throws SQLException {
        return trackDAO.findById(id, userId);
    }

    public ArrayList<Track> search(int userId, String text, int page) throws SQLException {
        return trackDAO.search(userId, text, PAGE_SIZE, (page - 1) * PAGE_SIZE);
    }

    public int getPageCount(int userId, String text) throws SQLException {
        int count = trackDAO.count(userId, text);
        return Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);
    }

    // БП "Изменение метаданных"
    public void updateMetadata(Track track, String title, String artist, String album,
                               String genre, String year) throws AppException, SQLException {
        track.setTitle(checkField(title, "Название", 255));
        track.setArtist(checkField(artist, "Исполнитель", 255));
        track.setAlbum(checkField(album, "Альбом", 255));
        track.setGenre(checkField(genre, "Жанр", 100));
        if (track.getTitle().isEmpty()) {
            throw new AppException("Название не может быть пустым");
        }

        year = year.trim();
        track.setYear(readYear(year));
        // год можно не указывать, но неправильный указать нельзя
        if (!year.isEmpty() && (year.length() != 4 || track.getYear() == null)) {
            throw new AppException("Год должен быть числом от " + MIN_YEAR + " до " + Year.now().getValue());
        }

        if (!trackDAO.updateMetadata(track)) {
            throw new AppException("Трек не найден");
        }
    }

    // БП "Действия с библиотекой"
    public void delete(Track track) throws AppException, IOException, SQLException {
        if (!trackDAO.lock(track.getId())) {
            throw new AppException("Трек сейчас обрабатывается, подождите");
        }
        try {
            trackDAO.delete(track.getId(), track.getUserId());
        } catch (SQLException e) {
            trackDAO.unlock(track.getId());
            throw e;
        }
        storage.deleteFolder(storage.getFolder(track.getFilePath()));
    }

    private String readTag(AudioInfo info, String name, int length) {
        return TextUtil.limit(TextUtil.clean(info.getTag(name)), length);
    }

    private String checkField(String value, String name, int length) throws AppException {
        String text = TextUtil.clean(value);
        if (text.length() > length) {
            throw new AppException(name + ": не больше " + length + " символов");
        }
        return text;
    }

    // из "1988-05-01" получаем 1988
    private Integer readYear(String text) {
        if (!text.matches("\\d{4}.*")) {
            return null;
        }
        int year = Integer.parseInt(text.substring(0, 4));
        if (year < MIN_YEAR || year > Year.now().getValue()) {
            return null;
        }
        return year;
    }
}
