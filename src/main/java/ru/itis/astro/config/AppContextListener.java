package ru.itis.astro.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.repository.*;
import ru.itis.astro.repository.jdbс.*;
import ru.itis.astro.service.AstroMatchingService;
import ru.itis.astro.service.CatalogService;
import ru.itis.astro.service.MatrixCalculatorService;
import ru.itis.astro.service.UserService;

import javax.sql.DataSource;

@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("Инициализация ServletContext и регистрация зависимостей...");
        ServletContext ctx = sce.getServletContext();

        DataSource dataSource = DatabaseConfig.getDataSource();

        JdbсUserRepository userRepo = new JdbсUserRepository(dataSource);
        AstroServiceRepository serviceRepo = new JdbcAstroServiceRepository(dataSource);
        DestinyMatrixRepository matrixRepo = new JdbcDestinyMatrixRepository(dataSource);
        ArcanaRepository arcanaRepo = new JdbcArcanaRepository(dataSource);
        OrderRepository orderRepo = new JdbcOrderRepository(dataSource);

        MatrixCalculatorService matrixCalculator = new MatrixCalculatorService();
        AstroMatchingService astroMatching = new AstroMatchingService();

        UserService userService = new UserService(userRepo, matrixRepo, matrixCalculator);
        CatalogService catalogService = new CatalogService(serviceRepo, userRepo, matrixRepo, astroMatching);

        ctx.setAttribute("userRepository", userRepo);
        ctx.setAttribute("astroServiceRepository", serviceRepo);
        ctx.setAttribute("destinyMatrixRepository", matrixRepo);
        ctx.setAttribute("arcanaRepository", arcanaRepo);
        ctx.setAttribute("orderRepository", orderRepo);
        ctx.setAttribute("matrixCalculatorService", matrixCalculator);
        ctx.setAttribute("astroMatchingService", astroMatching);
        ctx.setAttribute("userService", userService);
        ctx.setAttribute("catalogService", catalogService);

        log.info("Все сервисы и репозитории успешно зарегистрированы в ServletContext");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        log.info("Остановка сервера. Освобождение ресурсов HikariCP...");
        DatabaseConfig.shutdown();
    }
}