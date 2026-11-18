package ru.itis.astro.filter;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.model.User;

import java.io.IOException;

@WebFilter(urlPatterns = {"/master/*"})
public class RoleFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RoleFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        User currentUser = (session != null) ? (User) session.getAttribute("currentUser") : null;

        //сессии нет — перенаправляем на вход (страховка на случай, если RoleFilter сработает раньше AuthFilter)
        if (currentUser == null) {
            resp.sendRedirect(req.getContextPath() + "/auth?action=login");
            return;
        }

        // пускаем только MASTER
        if ("MASTER".equals(currentUser.getRole())) {
            log.info(currentUser.getPasswordHash());
            chain.doFilter(request, response);
        } else {
            log.warn("Попытка несанкционированного доступа в кабинет мастера пользователем id={}, role={}",
                    currentUser.getId(), currentUser.getRole());
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ разрешён только пользователям с ролью MASTER");
        }
    }
}