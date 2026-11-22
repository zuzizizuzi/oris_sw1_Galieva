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
import ru.itis.astro.service.OrderService;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    private OrderService orderService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.orderService = (OrderService) config.getServletContext().getAttribute("orderService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("true".equals(req.getParameter("success"))) {
            req.setAttribute("isSuccess", true);
            req.getRequestDispatcher("/WEB-INF/jsp/order-confirm.jsp").forward(req, resp);
            return;
        }

        String serviceIdParam = req.getParameter("serviceId");
        if (serviceIdParam == null || serviceIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        try {
            long serviceId = Long.parseLong(serviceIdParam);
            HttpSession session = req.getSession(false);
            User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

            Optional<AstroServiceItem> serviceOpt = orderService.getServiceForOrder(serviceId, currentUser);
            if (serviceOpt.isPresent()) {
                req.setAttribute("serviceItem", serviceOpt.get());
                req.getRequestDispatcher("/WEB-INF/jsp/order-confirm.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/catalog");
            }
        } catch (IllegalStateException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog?error=" + e.getMessage());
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
        if (serviceIdParam == null || serviceIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        try {
            long serviceId = Long.parseLong(serviceIdParam);
            orderService.createOrder(currentUser, serviceId, req.getParameter("question"));
            resp.sendRedirect(req.getContextPath() + "/order?success=true");
        } catch (IllegalStateException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog?error=" + e.getMessage());
        } catch (IllegalArgumentException e) {
            if ("empty_question".equals(e.getMessage())) {
                resp.sendRedirect(req.getContextPath() + "/order?serviceId=" + serviceIdParam + "&error=empty_question");
            } else {
                resp.sendRedirect(req.getContextPath() + "/catalog");
            }
        }
    }
}