package audioeditor.servlet;

import audioeditor.service.TextUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

// список треков, поиск и страницы
@WebServlet("/library")
public class LibraryServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            int userId = getUserId(request);
            String search = TextUtil.limit(TextUtil.clean(getText(request, "q")), 100);
            int pages = trackService.getPageCount(userId, search);
            int page = Math.min(pages, Math.max(1, getInt(request, "page")));

            request.setAttribute("tracks", trackService.search(userId, search, page));
            request.setAttribute("search", search);
            request.setAttribute("currentPage", page);
            request.setAttribute("pageCount", pages);
            show(request, response, "library");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
