package audioeditor.servlet;

import audioeditor.exception.AppException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.SQLException;

// БП "Сохранение трека"
@WebServlet("/upload")
// сервер примет до 100 МБ, лимит 50 МБ проверяет TrackService
@MultipartConfig(maxRequestSize = 100 * 1024 * 1024)
public class UploadServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        int userId = getUserId(request);
        try {
            Part part;
            try {
                part = request.getPart("audio");
            } catch (IllegalStateException e) {
                throw new AppException("Превышен лимит размера: файл должен быть не больше 50 МБ");
            }
            if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null) {
                throw new AppException("Выберите аудиофайл");
            }

            int id;
            try (InputStream input = part.getInputStream()) {
                id = trackService.upload(userId, part.getSubmittedFileName(), part.getSize(), input);
            }
            saveLog(userId, id, "UPLOAD", true);
            setMessage(request, "Трек загружен", "success");
            redirect(request, response, "/track?id=" + id);
        } catch (AppException e) {
            if (e.getCause() != null) {
                log("Ошибка загрузки: " + e.getCause());
            }
            saveLog(userId, null, "UPLOAD", false);
            setMessage(request, e.getMessage(), "error");
            redirect(request, response, "/library");
        } catch (SQLException e) {
            saveLog(userId, null, "UPLOAD", false);
            throw new ServletException(e);
        }
    }
}
