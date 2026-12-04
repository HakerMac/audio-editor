package audioeditor.servlet;

import audioeditor.exception.AppException;
import audioeditor.model.Track;
import audioeditor.operation.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;

import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;

// все действия с треком
@WebServlet({"/track/metadata", "/track/cover", "/track/trim", "/track/effects", "/track/restore", "/track/delete"})
@MultipartConfig(maxRequestSize = 100 * 1024 * 1024)
public class TrackActionServlet extends BaseServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // из "/track/trim" получаем "TRIM"
        String action = request.getServletPath().substring("/track/".length()).toUpperCase();
        int userId = getUserId(request);
        int id = getInt(request, "id");
        Integer logTrackId = null;

        try {
            Track track = trackService.findTrack(id, userId);
            if (track == null) {
                saveLog(userId, null, action, false);
                setMessage(request, "Трек не найден", "error");
                redirect(request, response, "/library");
                return;
            }
            logTrackId = id;

            String message;
            String nextPage = "/track?id=" + id;
            if (action.equals("METADATA")) {
                trackService.updateMetadata(track, getText(request, "title"), getText(request, "artist"),
                        getText(request, "album"), getText(request, "genre"), getText(request, "year"));
                message = "Данные обновлены";
            } else if (action.equals("COVER")) {
                saveCover(request, track);
                message = "Обложка сохранена";
            } else if (action.equals("TRIM")) {
                ArrayList<AudioOperation> operations = new ArrayList<>();
                operations.add(new TrimOperation(getNumber(request, "start"), getNumber(request, "end")));
                audioService.process(id, userId, action, operations);
                message = "Трек обрезан";
            } else if (action.equals("EFFECTS")) {
                audioService.process(id, userId, action, readEffects(request));
                message = "Эффекты применены. Прослушайте результат, прежнюю версию можно вернуть из истории";
            } else if (action.equals("RESTORE")) {
                audioService.restore(id, getInt(request, "editId"));
                message = "Версия восстановлена";
            } else {
                trackService.delete(track);
                logTrackId = null; // трека больше нет
                message = "Трек удален";
                nextPage = "/library";
            }

            saveLog(userId, logTrackId, action, true);
            setMessage(request, message, "success");
            redirect(request, response, nextPage);
        } catch (AppException e) {
            if (e.getCause() != null) {
                log("Ошибка действия " + action + ": " + e.getCause());
            }
            saveLog(userId, logTrackId, action, false);
            setMessage(request, e.getMessage(), "error");
            redirect(request, response, "/track?id=" + id);
        } catch (SQLException | IOException e) {
            saveLog(userId, logTrackId, action, false);
            throw new ServletException(e);
        }
    }

    private void saveCover(HttpServletRequest request, Track track)
            throws AppException, SQLException, IOException, ServletException {
        Part part;
        try {
            part = request.getPart("cover");
        } catch (IllegalStateException e) {
            throw new AppException("Превышен лимит размера обложки: не больше 5 МБ");
        }
        if (part == null || part.getSize() == 0 || part.getSubmittedFileName() == null) {
            throw new AppException("Выберите картинку");
        }
        try (InputStream input = part.getInputStream()) {
            coverService.replace(track, part.getSubmittedFileName(), part.getSize(), input);
        }
    }

    // берем только то, что пользователь изменил
    private ArrayList<AudioOperation> readEffects(HttpServletRequest request) throws AppException {
        double speed = getNumber(request, "speed");
        double bass = getNumber(request, "bass");
        double middle = getNumber(request, "middle");
        double treble = getNumber(request, "treble");
        double volume = getNumber(request, "volume");
        double fadeIn = getNumber(request, "fadeIn");
        double fadeOut = getNumber(request, "fadeOut");

        ArrayList<AudioOperation> list = new ArrayList<>();
        if (speed != 1) list.add(new SpeedOperation(speed));
        if (bass != 0) list.add(new BassOperation(bass));
        if (middle != 0) list.add(new EqualizerOperation(1000, middle));
        if (treble != 0) list.add(new EqualizerOperation(8000, treble));
        if (volume != 100) list.add(new VolumeOperation(volume));
        // затухание последним, ему нужна новая длина трека
        if (fadeIn != 0 || fadeOut != 0) list.add(new FadeOperation(fadeIn, fadeOut));
        return list;
    }
}
