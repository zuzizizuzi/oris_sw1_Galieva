package ru.itis.astro.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.AstroServiceRepository;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    private AstroServiceRepository serviceRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.serviceRepository = (AstroServiceRepository) config.getServletContext().getAttribute("astroServiceRepository");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String serviceIdParam = req.getParameter("serviceId");
        String success = req.getParameter("success");

        if ("true".equals(success)) {
            req.setAttribute("isSuccess", true);
            req.getRequestDispatcher("/WEB-INF/jsp/order-confirm.jsp").forward(req, resp);
            return;
        }

        if (serviceIdParam == null || serviceIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        try {
            long serviceId = Long.parseLong(serviceIdParam);
            Optional<AstroServiceItem> serviceOpt = serviceRepository.findById(serviceId);

            if (serviceOpt.isPresent()) {
                AstroServiceItem item = serviceOpt.get();

                HttpSession session = req.getSession(false);
                User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

                // Блокировка: мастер не может заказать свою же услугу
                if (currentUser != null && item.getMasterId().equals(currentUser.getId())) {
                    resp.sendRedirect(req.getContextPath() + "/catalog?error=self_order");
                    return;
                }

                req.setAttribute("serviceItem", item);
                req.getRequestDispatcher("/WEB-INF/jsp/order-confirm.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/catalog");
            }
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth?action=login");
            return;
        }

        String serviceIdParam = req.getParameter("serviceId");
        if (serviceIdParam != null && !serviceIdParam.isBlank()) {
            try {
                long serviceId = Long.parseLong(serviceIdParam);
                Optional<AstroServiceItem> serviceOpt = serviceRepository.findById(serviceId);

                // Защита от прямого POST-запроса на свой же товар
                if (serviceOpt.isPresent() && serviceOpt.get().getMasterId().equals(currentUser.getId())) {
                    resp.sendRedirect(req.getContextPath() + "/catalog?error=self_order");
                    return;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        // Перенаправление по паттерну PRG
        resp.sendRedirect(req.getContextPath() + "/order?success=true");
    }
}