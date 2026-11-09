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
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@WebServlet("/master/services")
public class MasterServiceServlet extends HttpServlet {

    private AstroServiceRepository serviceRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.serviceRepository = (AstroServiceRepository) config.getServletContext().getAttribute("astroServiceRepository");
    }

    //Отображение реестра услуг мастера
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
    }

    // CREATE, UPDATE, DELETE (через параметры action)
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
            //удаление услуги по ID
            long serviceId = Long.parseLong(req.getParameter("serviceId"));
            serviceRepository.deleteById(serviceId);
        } else if ("toggle".equals(action)) {
            //смена статуса активности через выгрузку сущности и update(item)
            long serviceId = Long.parseLong(req.getParameter("serviceId"));
            boolean currentStatus = Boolean.parseBoolean(req.getParameter("status"));

            serviceRepository.findById(serviceId).ifPresent(item -> {
                item.setActive(!currentStatus);
                serviceRepository.update(item);
            });
        } else {
            //создание новой услуги
            String title = req.getParameter("title");
            String description = req.getParameter("description");
            BigDecimal price = new BigDecimal(req.getParameter("price"));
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
        }

        //Защита от дублирования при F5: чистый PRG (Post-Redirect-Get)
        resp.sendRedirect(req.getContextPath() + "/master/services");
    }
}