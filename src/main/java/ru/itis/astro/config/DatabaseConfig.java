package ru.itis.astro.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {
    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);
    private static volatile HikariDataSource dataSource;

    private DatabaseConfig() {
    }

    //пул. двойная проверка с блокировкой
    public static DataSource getDataSource() {
        if (dataSource == null) {
            synchronized (DatabaseConfig.class) {
                if (dataSource == null) {
                    initDataSource();
                }
            }
        }
        return dataSource;
    }

    private static void initDataSource() {
        Properties props = new Properties();
        //читаем из resources
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                //log.error("Файл db.properties не найден в каталоге resources!");
                throw new IllegalStateException("Конфигурационный файл db.properties отсутствует");
            }
            props.load(input);
        } catch (IOException e) {
            //log.error("Ошибка при чтении db.properties", e);
            throw new RuntimeException("Не удалось загрузить настройки БД", e);
        }
        String dbUrl = getEnvOrProp("DB_URL", props, "db.url");
        String dbUser = getEnvOrProp("DB_USERNAME", props, "db.username");
        String dbPassword = getEnvOrProp("DB_PASSWORD", props, "db.password");

        if (dbPassword == null || dbPassword.isBlank()) {
            throw new IllegalStateException("Пароль БД не задан! Укажите переменную окружения DB_PASSWORD.");
        }
        //настройка параметров
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(props.getProperty("db.driver"));
        config.setJdbcUrl(dbUrl);
        config.setUsername(dbUser);
        config.setPassword(dbPassword);
        // Ограничения и тайм-ауты пула
        int poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));
        config.setMaximumPoolSize(poolSize);
        config.setConnectionTimeout(30000); // 30 секунд ожидания свободного коннекта
        config.setIdleTimeout(600000);      // 10 минут простоя до очистки неактивного коннекта
        config.setMaxLifetime(1800000);     // 30 минут максимального жизненного цикла одного коннекта

        dataSource = new HikariDataSource(config);
        log.info("HikariCP успешно запущен. Пул на {} соединений к {}", poolSize, dbUrl);
    }

    private static String getEnvOrProp(String envKey, Properties props, String propKey) {
        String envVal = System.getenv(envKey);
        return (envVal != null && !envVal.isBlank()) ? envVal : props.getProperty(propKey);
    }

    //закрытие сессии при остановке томката
    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("Пул HikariCP успешно закрыт");
        }
    }
}