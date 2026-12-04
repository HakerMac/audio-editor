package audioeditor.servlet;

import audioeditor.model.Track;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.nio.file.Files;
import java.sql.SQLException;

// отдает браузеру звук и обложку
@WebServlet({"/media/audio", "/media/cover"})
public class MediaServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Track track = trackService.findTrack(getInt(request, "id"), getUserId(request));
            if (track == null) {
                response.sendError(404);
                return;
            }
            boolean isAudio = request.getServletPath().equals("/media/audio");
            String path = track.getCoverPath();
            if (isAudio) {
                path = track.getFilePath();
            }
            if (path == null || !storage.getFile(path).exists()) {
                response.sendError(404);
                return;
            }

            File file = storage.getFile(path);
            response.setHeader("Cache-Control", "no-store");
            if (isAudio) {
                sendAudio(request, response, file);
            } else {
                response.setContentType("image/jpeg");
                Files.copy(file.toPath(), response.getOutputStream());
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    // плеер просит файл кусками, например "bytes=100-200", так работает перемотка
    private void sendAudio(HttpServletRequest request, HttpServletResponse response, File file) throws IOException {
        long size = file.length();
        long start = 0;
        long end = size - 1;

        String range = request.getHeader("Range");
        if (range != null && range.matches("bytes=\\d{1,15}-\\d{0,15}")) {
            String[] parts = range.substring("bytes=".length()).split("-");
            start = Long.parseLong(parts[0]);
            if (parts.length > 1) {
                end = Math.min(end, Long.parseLong(parts[1]));
            }
            if (start > end) {
                response.setStatus(416); // такого куска в файле нет
                return;
            }
            response.setStatus(206); // отдаем часть файла
            response.setHeader("Content-Range", "bytes " + start + "-" + end + "/" + size);
        }

        if (file.getName().endsWith(".mp3")) {
            response.setContentType("audio/mpeg");
        } else if (file.getName().endsWith(".wav")) {
            response.setContentType("audio/wav");
        } else {
            response.setContentType("audio/flac");
        }
        response.setHeader("Accept-Ranges", "bytes");
        long left = end - start + 1;
        response.setContentLengthLong(left);

        try (FileInputStream input = new FileInputStream(file)) {
            input.skipNBytes(start);
            OutputStream output = response.getOutputStream();
            byte[] buffer = new byte[16384];
            int count;
            while (left > 0 && (count = input.read(buffer, 0, (int) Math.min(buffer.length, left))) != -1) {
                output.write(buffer, 0, count);
                left -= count;
            }
        }
    }
}
