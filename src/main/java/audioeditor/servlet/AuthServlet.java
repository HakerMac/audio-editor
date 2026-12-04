package audioeditor.servlet;

import audioeditor.exception.AppException;
import audioeditor.model.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.SQLException;

// вход, регистрация и выход
@WebServlet({"/login", "/register", "/logout"})
public class AuthServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getServletPath().equals("/register")) {
            show(request, response, "register");
        } else {
            show(request, response, "login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        if (path.equals("/logout")) {
            request.getSession().invalidate();
            redirect(request, response, "/");
            return;
        }

        String email = getText(request, "email");
        String password = getText(request, "password");
        try {
            User user;
            String action;
            if (path.equals("/register")) {
                user = authService.register(email, getText(request, "username"), password);
                action = "REGISTER";
            } else {
                user = authService.login(email, password);
                action = "LOGIN";
            }

            HttpSession session = request.getSession();
            request.changeSessionId(); // защита от подмены сессии
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());

            saveLog(user.getId(), null, action, true);
            redirect(request, response, "/library");
        } catch (AppException e) {
            request.setAttribute("error", e.getMessage());
            show(request, response, path.substring(1)); // login или register
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }
}
