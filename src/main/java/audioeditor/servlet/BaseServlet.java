package audioeditor.servlet;

import audioeditor.dao.*;
import audioeditor.exception.AppException;
import audioeditor.service.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

// общие методы всех сервлетов
public abstract class BaseServlet extends HttpServlet {
    protected AuthService authService;
    protected TrackService trackService;
    protected CoverService coverService;
    protected AudioService audioService;
    protected ExportService exportService;
    protected FileStorage storage;
    protected EditDAO editDAO;
    protected LogDAO logDAO;

    @Override
    public void init() {
        authService = (AuthService) getServletContext().getAttribute("authService");
        trackService = (TrackService) getServletContext().getAttribute("trackService");
        coverService = (CoverService) getServletContext().getAttribute("coverService");
        audioService = (AudioService) getServletContext().getAttribute("audioService");
        exportService = (ExportService) getServletContext().getAttribute("exportService");
        storage = (FileStorage) getServletContext().getAttribute("storage");
        editDAO = (EditDAO) getServletContext().getAttribute("editDAO");
        logDAO = (LogDAO) getServletContext().getAttribute("logDAO");
    }

    protected int getUserId(HttpServletRequest request) {
        return (Integer) request.getSession().getAttribute("userId");
    }

    protected String getText(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null) {
            return "";
        }
        return value;
    }

    protected int getInt(HttpServletRequest request, String name) {
        try {
            return Integer.parseInt(getText(request, name));
        } catch (NumberFormatException e) {
            return 0; // записи с id 0 не бывает
        }
    }

    protected double getNumber(HttpServletRequest request, String name) throws AppException {
        try {
            double value = Double.parseDouble(getText(request, name).replace(',', '.'));
            if (!Double.isFinite(value)) {
                throw new AppException("Недопустимое значение параметра");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new AppException("Все параметры должны быть числами");
        }
    }

    // сообщение покажется один раз на следующей странице
    protected void setMessage(HttpServletRequest request, String text, String type) {
        request.getSession().setAttribute("message", text);
        request.getSession().setAttribute("messageType", type);
    }

    protected void redirect(HttpServletRequest request, HttpServletResponse response, String path)
            throws IOException {
        response.sendRedirect(request.getContextPath() + path);
    }

    protected void show(HttpServletRequest request, HttpServletResponse response, String page)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + page + ".jsp").forward(request, response);
    }

    protected void saveLog(int userId, Integer trackId, String action, boolean success) {
        try {
            logDAO.add(userId, trackId, action, success);
        } catch (SQLException e) {
            log("Не удалось записать лог действий", e);
        }
    }
}
