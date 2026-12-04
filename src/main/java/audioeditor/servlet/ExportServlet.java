package audioeditor.servlet;

import audioeditor.exception.AppException;
import audioeditor.model.Track;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.*;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.SQLException;

// БП "Сохранение готового трека"
@WebServlet("/track/export")
public class ExportServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int userId = getUserId(request);
        int id = getInt(request, "id");
        String format = getText(request, "format");
        try {
            Track track = trackService.findTrack(id, userId);
            if (track == null) {
                saveLog(userId, null, "EXPORT", false);
                setMessage(request, "Трек не найден", "error");
                redirect(request, response, "/library");
                return;
            }
            File file = exportService.export(track, format, getInt(request, "bitrate"));
            try {
                saveLog(userId, id, "EXPORT", true);
                String name = exportService.getFileName(track, getText(request, "fileName"), format);
                // кодируем, чтобы имя могло быть на русском
                String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8).replace("+", "%20");
                response.setContentType("application/octet-stream");
                response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encoded);
                response.setContentLengthLong(file.length());
                Files.copy(file.toPath(), response.getOutputStream());
            } finally {
                file.delete();
            }
        } catch (AppException e) {
            if (e.getCause() != null) {
                log("Ошибка экспорта: " + e.getCause());
            }
            saveLog(userId, id, "EXPORT", false);
            setMessage(request, e.getMessage(), "error");
            redirect(request, response, "/track?id=" + id);
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
