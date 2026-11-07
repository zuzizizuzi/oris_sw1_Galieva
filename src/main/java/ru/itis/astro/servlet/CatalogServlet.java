package ru.itis.astro.servlet;

import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.itis.astro.dto.MasterMatchDto;
import ru.itis.astro.model.User;
import ru.itis.astro.service.CatalogService;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {"", "/catalog"})
public class CatalogServlet extends HttpServlet {

    private CatalogService catalogService;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.catalogService = (CatalogService) config.getServletContext().getAttribute("catalogService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        List<MasterMatchDto> catalogItems = catalogService.getCatalogForUser(currentUser);
        req.setAttribute("catalogItems", catalogItems);

        req.getRequestDispatcher("/WEB-INF/jsp/catalog.jsp").forward(req, resp);
    }
}