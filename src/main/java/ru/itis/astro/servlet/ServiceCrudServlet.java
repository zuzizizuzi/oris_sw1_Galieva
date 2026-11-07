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
import java.util.List;

@WebServlet("/master/services")
public class ServiceCrudServlet extends HttpServlet {

    private AstroServiceRepository serviceRepository;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.serviceRepository = (AstroServiceRepository) config.getServletContext().getAttribute("astroServiceRepository");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute("currentUser");

        List<AstroServiceItem> myServices = serviceRepository.findByMasterId(currentUser.getId());
        req.setAttribute("myServices", myServices);

        // Если передан параметр editId — подгружаем данные для формы редактирования
        String editIdStr = req.getParameter("editId");
        if (editIdStr != null && !editIdStr.isBlank()) {
            serviceRepository.findById(Long.parseLong(editIdStr))
                    .ifPresent(item -> req.setAttribute("editingService", item));
        }

        req.getRequestDispatcher("/WEB-INF/jsp/master-services.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (User) session.getAttribute("currentUser");

        String action = req.getParameter("action");

        if ("delete".equals(action)) {
            Long id = Long.parseLong(req.getParameter("id"));
            serviceRepository.deleteById(id);
        } else if ("save".equals(action)) {
            String idStr = req.getParameter("id");
            String title = req.getParameter("title");
            String description = req.getParameter("description");
            BigDecimal price = new BigDecimal(req.getParameter("price"));
            Long specializationId = Long.parseLong(req.getParameter("specializationId"));

            if (idStr != null && !idStr.isBlank()) {
                // UPDATE
                AstroServiceItem item = new AstroServiceItem();
                item.setId(Long.parseLong(idStr));
                item.setMasterId(currentUser.getId());
                item.setSpecializationId(specializationId);
                item.setTitle(title);
                item.setDescription(description);
                item.setPrice(price);
                item.setActive(true);
                serviceRepository.update(item);
            } else {
                // CREATE
                AstroServiceItem item = new AstroServiceItem();
                item.setMasterId(currentUser.getId());
                item.setSpecializationId(specializationId);
                item.setTitle(title);
                item.setDescription(description);
                item.setPrice(price);
                item.setActive(true);
                serviceRepository.save(item);
            }
        }

        // PRG (Post-Redirect-Get): исключает повторное добавление услуги при F5/обновлении страницы
        resp.sendRedirect(req.getContextPath() + "/master/services");
    }
}