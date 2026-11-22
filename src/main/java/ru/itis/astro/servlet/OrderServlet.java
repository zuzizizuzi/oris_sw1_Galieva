package ru.itis.astro.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.model.Order;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.jdbс.JdbcAstroServiceRepository;
import ru.itis.astro.repository.OrderRepository;
import ru.itis.astro.service.MatrixCalculatorService;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet("/order")
public class OrderServlet extends HttpServlet {

    private JdbcAstroServiceRepository serviceRepository;
    private OrderRepository orderRepository;
    private DestinyMatrixRepository matrixRepository;
    private MatrixCalculatorService calculatorService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.serviceRepository = (JdbcAstroServiceRepository) config.getServletContext().getAttribute("astroServiceRepository");
        this.orderRepository = (OrderRepository) config.getServletContext().getAttribute("orderRepository");
        this.matrixRepository = (DestinyMatrixRepository) config.getServletContext().getAttribute("destinyMatrixRepository");
        this.calculatorService = (MatrixCalculatorService) config.getServletContext().getAttribute("matrixCalculatorService");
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
        if (serviceIdParam == null || serviceIdParam.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
            return;
        }

        try {
            long serviceId = Long.parseLong(serviceIdParam);
            Optional<AstroServiceItem> serviceOpt = serviceRepository.findById(serviceId);

            if (serviceOpt.isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/catalog");
                return;
            }

            AstroServiceItem service = serviceOpt.get();

            // Защита от прямого POST-запроса на свой же товар
            if (service.getMasterId().equals(currentUser.getId())) {
                resp.sendRedirect(req.getContextPath() + "/catalog?error=self_order");
                return;
            }

            String questionRaw = req.getParameter("question");
            if (questionRaw == null || questionRaw.trim().isEmpty()) {
                resp.sendRedirect(req.getContextPath() + "/order?serviceId=" + serviceId + "&error=empty_question");
                return;
            }
            String clientQuestion = questionRaw.trim();
            // Достаём матрицу клиента (или рассчитываем и сохраняем, если её ещё нет)
            List<DestinyMatrix> matrices = matrixRepository.findByUserId(currentUser.getId());
            DestinyMatrix matrix = matrices.isEmpty()
                    ? matrixRepository.save(calculatorService.calculateMatrix(
                        currentUser.getId(), "Моя Матрица", currentUser.getBirthDate()))
                    : matrices.get(0);

            Order order = new Order();
            order.setClientId(currentUser.getId());
            order.setServiceId(service.getId());
            order.setMatrixId(matrix.getId());
            order.setPriceAtPurchase(service.getPrice());
            order.setClientQuestion(clientQuestion);
            order.setStatus("NEW");

            orderRepository.save(order);
            resp.sendRedirect(req.getContextPath() + "/order?success=true");

        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/catalog");
        }
    }
}