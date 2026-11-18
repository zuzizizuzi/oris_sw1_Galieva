package ru.itis.astro.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.astro.model.User;
import ru.itis.astro.service.UserService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Optional;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {

    private UserService userService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.userService = (UserService) config.getServletContext().getAttribute("userService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "login";
        }

        switch (action) {
            case "register" -> req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
            case "logout" -> {
                HttpSession session = req.getSession(false);
                if (session != null) {
                    session.invalidate();
                }
                resp.sendRedirect(req.getContextPath() + "/catalog");
            }
            default -> req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");

        if ("register".equals(action)) {
            handleRegister(req, resp);
        } else {
            handleLogin(req, resp);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || password == null || email.isBlank() || password.isBlank()) {
            req.setAttribute("errorMessage", "Заполните все обязательные поля");
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
            return;
        }

        Optional<User> userOpt = userService.authenticate(email.trim(), password);
        if (userOpt.isPresent()) {
            User safeUser = userOpt.get();
            safeUser.setPasswordHash(null); // Не храним хеш пароля в HttpSession!
            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", safeUser);
            resp.sendRedirect(req.getContextPath() + "/catalog");
        } else {
            req.setAttribute("errorMessage", "Неверный адрес почты или пароль");
            req.getRequestDispatcher("/WEB-INF/jsp/login.jsp").forward(req, resp);
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String password = req.getParameter("password");
        String role = req.getParameter("role");
        String birthDateStr = req.getParameter("birthDate");
        String bio = req.getParameter("bio");

        try {
            String cleanName = (name != null) ? name.trim() : "";
            String cleanEmail = (email != null) ? email.trim() : "";
            String cleanBio = (bio != null) ? bio.trim() : null;

            LocalDate birthDate = LocalDate.parse(birthDateStr);
            User registeredUser = userService.register(cleanName, cleanEmail, password, role, birthDate, cleanBio);
            registeredUser.setPasswordHash(null); // Не храним хеш пароля в HttpSession!

            HttpSession session = req.getSession(true);
            session.setAttribute("currentUser", registeredUser);
            resp.sendRedirect(req.getContextPath() + "/catalog");
        } catch (DateTimeParseException e) {
            req.setAttribute("errorMessage", "Некорректная дата рождения");
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
        } catch (IllegalArgumentException e) {
            req.setAttribute("errorMessage", e.getMessage());
            req.getRequestDispatcher("/WEB-INF/jsp/register.jsp").forward(req, resp);
        }
    }
}