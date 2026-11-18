package ru.itis.astro.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.Order;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.OrderRepository;
import ru.itis.astro.repository.UserRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet("/master/services")
public class MasterServiceServlet extends HttpServlet {

    private AstroServiceRepository serviceRepository;
    private UserRepository userRepository;
    private OrderRepository orderRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.serviceRepository = (AstroServiceRepository) config.getServletContext().getAttribute("astroServiceRepository");
        this.userRepository = (UserRepository) config.getServletContext().getAttribute("userRepository");
        this.orderRepository = (OrderRepository) config.getServletContext().getAttribute("orderRepository");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth?action=login");
            return;
        }

        List<AstroServiceItem> services = serviceRepository.findByMasterId(currentUser.getId());
        req.setAttribute("masterServices", services);
        req.getRequestDispatcher("/WEB-INF/jsp/master-services.jsp").forward(req, resp);

        List<Order> incomingOrders = orderRepository.findByMasterId(currentUser.getId());
        req.setAttribute("incomingOrders", incomingOrders);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth?action=login");
            return;
        }

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            long serviceId = Long.parseLong(req.getParameter("serviceId"));
            serviceRepository.findById(serviceId).ifPresent(item -> {
                if (item.getMasterId().equals(currentUser.getId())) {
                    serviceRepository.deleteById(serviceId);
                }
            });
        } else if ("toggle".equals(action)) {
            long serviceId = Long.parseLong(req.getParameter("serviceId"));
            boolean currentStatus = Boolean.parseBoolean(req.getParameter("status"));

            serviceRepository.findById(serviceId).ifPresent(item -> {
                if (item.getMasterId().equals(currentUser.getId())) {
                    item.setActive(!currentStatus);
                    serviceRepository.update(item);
                }
            });

        } else if ("reply_order".equals(action)) {
            long orderId = Long.parseLong(req.getParameter("orderId"));
            String responseRaw = req.getParameter("masterResponse");
            String cleanResponse = (responseRaw != null) ? responseRaw.trim() : "";
            if (!cleanResponse.isBlank()) {
                orderRepository.updateStatusAndResponse(orderId, "COMPLETED", cleanResponse);
            }
        } else {
            String titleRaw = req.getParameter("title");
            String descriptionRaw = req.getParameter("description");
            String title = (titleRaw != null) ? titleRaw.trim() : "";
            String description = (descriptionRaw != null) ? descriptionRaw.trim() : "";

            if (!title.isBlank() && !description.isBlank()) {
                BigDecimal price = new BigDecimal(req.getParameter("price").trim());
                long specializationId = Long.parseLong(req.getParameter("specializationId"));

                AstroServiceItem newItem = new AstroServiceItem(
                        null,
                        currentUser.getId(),
                        specializationId,
                        title,
                        description,
                        price,
                        true,
                        LocalDateTime.now()
                );
                serviceRepository.save(newItem);

                //связь M2M в таблицу master_specializations
                userRepository.addMasterSpecialization(currentUser.getId(), specializationId);
            }
        }

        resp.sendRedirect(req.getContextPath() + "/master/services");
    }
}