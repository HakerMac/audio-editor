package audioeditor.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Set;

// без входа доступны главная, вход, регистрация, стили и скрипт
@WebFilter("/*")
public class AuthFilter extends HttpFilter {
    private static final Set<String> PUBLIC_PAGES =
            Set.of("", "/login", "/register", "/css/style.css", "/js/app.js");

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute("userId") != null;

        if (loggedIn || PUBLIC_PAGES.contains(request.getServletPath())) {
            chain.doFilter(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
