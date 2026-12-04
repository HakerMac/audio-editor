package audioeditor.service;

import audioeditor.exception.AppException;
import audioeditor.model.Track;

import java.io.*;

// БП "Сохранение готового трека"
public class ExportService {
    private FileStorage storage;
    private FFmpegService ffmpeg;

    public ExportService(FileStorage storage, FFmpegService ffmpeg) {
        this.storage = storage;
        this.ffmpeg = ffmpeg;
    }

    public File export(Track track, String format, int bitrate) throws AppException, IOException {
        if (!format.matches("mp3|wav|aac")) {
            throw new AppException("Неподдерживаемый формат экспорта");
        }
        if (bitrate != 128 && bitrate != 192 && bitrate != 256 && bitrate != 320) {
            throw new AppException("Неподдерживаемый битрейт");
        }

        File cover = null;
        if (track.getCoverPath() != null) {
            cover = storage.getFile(track.getCoverPath());
        }
        File output = File.createTempFile("export", "." + getExtension(format));
        try {
            ffmpeg.export(storage.getFile(track.getFilePath()), cover, output, track, format, bitrate);
            return output;
        } catch (AppException e) {
            output.delete();
            throw e;
        }
    }

    public String getFileName(Track track, String enteredName, String format) {
        String name = TextUtil.clean(enteredName);
        if (name.isEmpty()) {
            name = track.getTitle();
            if (track.getArtist() != null && !track.getArtist().isEmpty()) {
                name = track.getArtist() + " - " + name;
            }
        }
        // эти символы нельзя использовать в имени файла
        name = name.replaceAll("[\\\\/:*?\"<>|]", "_");
        return TextUtil.limit(name, 100) + "." + getExtension(format);
    }

    private String getExtension(String format) {
        if (format.equals("aac")) {
            return "m4a"; // чистый AAC не хранит теги
        }
        return format;
    }
}
