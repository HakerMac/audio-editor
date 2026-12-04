package audioeditor.service;

import audioeditor.exception.AppException;
import audioeditor.model.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.TimeUnit;

// только этот класс запускает ffmpeg и ffprobe
public class FFmpegService {
    // другие форматы FFmpeg открывать не будет
    private static final String INPUT_FORMATS = "mp3,wav,flac";

    public AudioInfo getInfo(File file) throws AppException, IOException {
        String output = run(List.of("ffprobe", "-v", "error", "-format_whitelist", INPUT_FORMATS,
                "-select_streams", "a:0",
                "-show_entries", "stream=codec_type:format=format_name,duration:format_tags",
                "-of", "default=noprint_wrappers=1", file.getPath()), "Не удалось прочитать аудиофайл");

        // ffprobe печатает строки вида "duration=215.3" и "TAG:title=Название"
        HashMap<String, String> values = new HashMap<>();
        for (String line : output.split("\\R")) {
            String[] parts = line.split("=", 2);
            if (parts.length == 2) {
                values.putIfAbsent(parts[0].toLowerCase(), parts[1]);
            }
        }

        String duration = values.get("duration");
        if (!"audio".equals(values.get("codec_type")) || duration == null || duration.equals("N/A")) {
            throw new AppException("В файле не найден звук");
        }
        return new AudioInfo(values);
    }

    // результат во FLAC, это сжатие без потери качества
    public void applyFilters(File input, File output, String filters) throws AppException, IOException {
        run(List.of("ffmpeg", "-nostdin", "-v", "error", "-y",
                "-format_whitelist", INPUT_FORMATS, "-i", input.getPath(),
                "-map", "0:a:0", "-map_metadata", "-1",
                "-af", filters, "-c:a", "flac", "-sample_fmt", "s16",
                output.getPath()), "Ошибка кодека или применения звуковых фильтров");
    }

    // теги и обложка записываются при скачивании
    public void export(File input, File cover, File output, Track track, String format, int bitrate)
            throws AppException, IOException {
        ArrayList<String> command = new ArrayList<>(List.of("ffmpeg", "-nostdin", "-v", "error", "-y",
                "-format_whitelist", INPUT_FORMATS, "-i", input.getPath()));

        boolean withCover = cover != null && !format.equals("wav");
        if (withCover) {
            command.addAll(List.of("-f", "jpeg_pipe", "-i", cover.getPath()));
        }
        command.addAll(List.of("-map", "0:a:0"));
        if (withCover) {
            command.addAll(List.of("-map", "1:v:0", "-c:v", "copy", "-disposition:v", "attached_pic"));
        }
        command.addAll(List.of("-map_metadata", "-1", "-af", "aformat=channel_layouts=stereo|mono"));

        if (format.equals("mp3")) {
            command.addAll(List.of("-c:a", "libmp3lame", "-b:a", bitrate + "k", "-id3v2_version", "3"));
        } else if (format.equals("aac")) {
            command.addAll(List.of("-c:a", "aac", "-b:a", bitrate + "k", "-f", "ipod"));
        } else {
            command.addAll(List.of("-c:a", "pcm_s16le"));
        }

        addTag(command, "title", track.getTitle());
        addTag(command, "artist", track.getArtist());
        addTag(command, "album", track.getAlbum());
        addTag(command, "genre", track.getGenre());
        if (track.getYear() != null) {
            addTag(command, "date", track.getYear().toString());
        }
        command.add(output.getPath());
        run(command, "Ошибка конвертации файла");
    }

    private void addTag(ArrayList<String> command, String name, String value) {
        if (value != null && !value.isEmpty()) {
            command.add("-metadata");
            command.add(name + "=" + value);
        }
    }

    // запускает программу и возвращает то, что она напечатала
    private String run(List<String> command, String errorText) throws AppException, IOException {
        File output = File.createTempFile("ffmpeg", ".txt");
        try {
            ProcessBuilder builder = new ProcessBuilder(command);
            builder.redirectErrorStream(true);
            builder.redirectOutput(output); // иначе процесс может зависнуть
            Process process = builder.start();

            if (!process.waitFor(180, TimeUnit.SECONDS)) {
                process.destroyForcibly();
                throw new AppException("Обработка заняла слишком много времени");
            }
            String text = new String(Files.readAllBytes(output.toPath()), StandardCharsets.UTF_8);
            if (process.exitValue() != 0) {
                throw new AppException(errorText, new IOException(text));
            }
            return text;
        } catch (InterruptedException e) {
            throw new AppException("Обработка прервана", e);
        } finally {
            output.delete();
        }
    }
}
