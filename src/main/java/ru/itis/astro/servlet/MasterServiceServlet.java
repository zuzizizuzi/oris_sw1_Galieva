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
import ru.itis.astro.service.MasterService;

import java.io.IOException;
import java.math.BigDecimal;

@WebServlet("/master/services")
public class MasterServiceServlet extends HttpServlet {

    private static final Logger log = LoggerFactory.getLogger(MasterServiceServlet.class);
    private MasterService masterService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.masterService = (MasterService) config.getServletContext().getAttribute("masterService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User currentUser = getCurrentUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth?action=login");
            return;
        }

        req.setAttribute("masterServices", masterService.getMasterServices(currentUser.getId()));
        req.setAttribute("incomingOrders", masterService.getIncomingOrders(currentUser.getId()));
        req.getRequestDispatcher("/WEB-INF/jsp/master-services.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        User currentUser = getCurrentUser(req);
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth?action=login");
            return;
        }

        String action = req.getParameter("action");

        try {
            if ("delete".equals(action)) {
                long serviceId = Long.parseLong(req.getParameter("serviceId"));
                try {
                    masterService.deleteService(currentUser.getId(), serviceId);
                } catch (SecurityException e) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
                    return;
                } catch (RuntimeException e) {
                    log.warn("Не удалось удалить услугу id={}", serviceId, e);
                    resp.sendRedirect(req.getContextPath() + "/master/services?error=has_orders");
                    return;
                }

            } else if ("toggle".equals(action)) {
                long serviceId = Long.parseLong(req.getParameter("serviceId"));
                masterService.toggleServiceStatus(currentUser.getId(), serviceId);

            } else if ("edit".equals(action)) {
                long serviceId = Long.parseLong(req.getParameter("serviceId"));
                long specializationId = Long.parseLong(req.getParameter("specializationId"));
                BigDecimal price = new BigDecimal(req.getParameter("price").trim());
                masterService.updateService(
                        currentUser.getId(),
                        serviceId,
                        specializationId,
                        req.getParameter("title"),
                        req.getParameter("description"),
                        price
                );

            } else if ("reply_order".equals(action)) {
                long orderId = Long.parseLong(req.getParameter("orderId"));
                masterService.replyToOrder(currentUser.getId(), orderId, req.getParameter("masterResponse"));

            } else {
                long specializationId = Long.parseLong(req.getParameter("specializationId"));
                String priceRaw = req.getParameter("price");
                if (priceRaw == null || priceRaw.isBlank()) {
                    resp.sendRedirect(req.getContextPath() + "/master/services?error=empty_fields");
                    return;
                }
                BigDecimal price = new BigDecimal(priceRaw.trim());
                masterService.createService(
                        currentUser.getId(),
                        specializationId,
                        req.getParameter("title"),
                        req.getParameter("description"),
                        price
                );
            }

            resp.sendRedirect(req.getContextPath() + "/master/services");

        } catch (SecurityException e) {
            log.warn("Попытка доступа к чужому ресурсу пользователем id={}", currentUser.getId());
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, e.getMessage());
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/master/services?error=invalid_number");
        } catch (IllegalArgumentException e) {
            resp.sendRedirect(req.getContextPath() + "/master/services?error=" + e.getMessage());
        }
    }

    private User getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (User) session.getAttribute("currentUser") : null;
    }
}