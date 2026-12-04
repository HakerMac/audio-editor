package audioeditor.servlet;

import audioeditor.model.Track;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

// страница редактора
@WebServlet("/track")
public class TrackServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Track track = trackService.findTrack(getInt(request, "id"), getUserId(request));
            if (track == null) {
                response.sendError(404);
                return;
            }
            request.setAttribute("track", track);
            request.setAttribute("edits", editDAO.findByTrack(track.getId()));
            show(request, response, "track");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
