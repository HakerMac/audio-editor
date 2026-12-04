package audioeditor.service;

import audioeditor.dao.*;
import audioeditor.exception.AppException;
import audioeditor.model.*;
import audioeditor.operation.AudioOperation;

import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;

// БП "Обрезание аудио" и "Добавление эффектов"
public class AudioService {
    private TrackDAO trackDAO;
    private EditDAO editDAO;
    private FileStorage storage;
    private FFmpegService ffmpeg;

    public AudioService(TrackDAO trackDAO, EditDAO editDAO, FileStorage storage, FFmpegService ffmpeg) {
        this.trackDAO = trackDAO;
        this.editDAO = editDAO;
        this.storage = storage;
        this.ffmpeg = ffmpeg;
    }

    public void process(int trackId, int userId, String type, ArrayList<AudioOperation> operations)
            throws AppException, IOException, SQLException {
        if (operations.isEmpty()) {
            throw new AppException("Измените хотя бы один параметр");
        }
        lockTrack(trackId);

        File output = null;
        boolean saved = false;
        try {
            // читаем после блокировки, чтобы взять последнюю версию
            Track track = trackDAO.findById(trackId, userId);
            File input = storage.getFile(track.getFilePath());
            double duration = ffmpeg.getInfo(input).getDuration();

            ArrayList<String> filters = new ArrayList<>();
            ArrayList<String> descriptions = new ArrayList<>();
            // полиморфизм: у каждой операции свои validate и getFilter
            for (AudioOperation operation : operations) {
                operation.validate(duration);
                filters.add(operation.getFilter(duration));
                descriptions.add(operation.getDescription());
                duration = operation.getNewDuration(duration);
            }
            if (type.equals("EFFECTS")) {
                filters.add("alimiter=limit=0.98:level=false"); // чтобы громкий звук не хрипел
            }

            String newPath = storage.newFileName(storage.getFolder(track.getFilePath()), "flac");
            output = storage.getFile(newPath);
            ffmpeg.applyFilters(input, output, String.join(",", filters));

            int newDuration = (int) ffmpeg.getInfo(output).getDuration();
            editDAO.saveVersion(trackId, type, String.join(", ", descriptions), newPath, newDuration);
            saved = true;
        } finally {
            trackDAO.unlock(trackId);
            if (!saved && output != null) {
                output.delete();
            }
        }
    }

    // возврат версии из истории
    public void restore(int trackId, int editId) throws AppException, IOException, SQLException {
        lockTrack(trackId);
        try {
            AudioEdit edit = editDAO.findById(editId, trackId);
            if (edit == null) {
                throw new AppException("Версия не найдена");
            }
            int duration = (int) ffmpeg.getInfo(storage.getFile(edit.getResultPath())).getDuration();
            editDAO.saveVersion(trackId, "RESTORE", "версия от " + edit.getCreatedText(),
                    edit.getResultPath(), duration);
        } finally {
            trackDAO.unlock(trackId);
        }
    }

    private void lockTrack(int trackId) throws AppException, SQLException {
        if (!trackDAO.lock(trackId)) {
            throw new AppException("Трек уже обрабатывается, подождите");
        }
    }
}
