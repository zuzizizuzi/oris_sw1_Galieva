package ru.itis.astro.config;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.UserRepository;
import ru.itis.astro.service.AstroMatchingService;
import ru.itis.astro.service.CatalogService;
import ru.itis.astro.service.MatrixCalculatorService;
import ru.itis.astro.service.UserService;

@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger log = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        log.info("Инициализация ServletContext и регистрация зависимостей...");
        ServletContext ctx = sce.getServletContext();

        // 1. Инициализация пула HikariCP
        DatabaseConfig.getDataSource();

        // 2. Репозитории
        UserRepository userRepo = new UserRepository();
        AstroServiceRepository serviceRepo = new AstroServiceRepository();
        DestinyMatrixRepository matrixRepo = new DestinyMatrixRepository();

        // 3. Расчётные модули
        MatrixCalculatorService matrixCalculator = new MatrixCalculatorService();
        AstroMatchingService astroMatching = new AstroMatchingService();

        // 4. Прикладные сервисы
        UserService userService = new UserService(userRepo, matrixRepo, matrixCalculator);
        CatalogService catalogService = new CatalogService(serviceRepo, userRepo, matrixRepo, astroMatching);

        // 5. Сохранение в ServletContext (IoC контейнер приложения)
        ctx.setAttribute("userRepository", userRepo);
        ctx.setAttribute("astroServiceRepository", serviceRepo);
        ctx.setAttribute("destinyMatrixRepository", matrixRepo);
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