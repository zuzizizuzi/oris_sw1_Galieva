package ru.itis.astro.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.model.User;
import ru.itis.astro.service.UserService;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet{
    private static final Logger log = LoggerFactory.getLogger(AuthServlet.class);
    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        if ("register".equals(action)) {
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
        } else {
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        try {
            if ("register".equals(action)) {
                //регистрация
                String name = req.getParameter("name");
                String email = req.getParameter("email");
                String password = req.getParameter("password");
                String role = req.getParameter("role");
                String birthDateStr = req.getParameter("birthDate");
                String bio = req.getParameter("bio");

                LocalDate birthDate = LocalDate.parse(birthDateStr);
                User registeredUser = userService.register(name, email, password, role, birthDate, bio);

                //создание сессии и сохранение нового пользователя
                HttpSession session = req.getSession(true);
                session.setAttribute("currentUser", registeredUser);

                //Редирект после успешной записи
                resp.sendRedirect(req.getContextPath() + "/catalog");
            } else {
                // Авторизация (Login)
                String email = req.getParameter("email");
                String password = req.getParameter("password");

                Optional<User> userOpt = userService.authenticate(email, password);
                if (userOpt.isPresent()) {
                    HttpSession session = req.getSession(true);
                    session.setAttribute("currentUser", userOpt.get());
                    resp.sendRedirect(req.getContextPath() + "/catalog");
                } else {
                    req.setAttribute("errorMessage", "Неверный логин или пароль");
                    req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
                }
            }
        } catch (Exception e) {
            log.error("Ошибка при обработке формы авторизации/регистрации", e);
            req.setAttribute("errorMessage", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/" + ("register".equals(action) ? "register.jsp" : "login.jsp")).forward(req, resp);
        }

    }
}
