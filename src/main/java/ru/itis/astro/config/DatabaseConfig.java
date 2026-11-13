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

    //выдача соединения репозиториям
    public static Connection getConnection() throws SQLException {
        return getDataSource().getConnection();
    }

    private static void initDataSource() {
        Properties props = new Properties();
        //читаем из resources
        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                log.error("Файл db.properties не найден в каталоге resources!");
                throw new IllegalStateException("Конфигурационный файл db.properties отсутствует");
            }
            props.load(input);
        } catch (IOException e) {
            log.error("Ошибка при чтении db.properties", e);
            throw new RuntimeException("Не удалось загрузить настройки БД", e);
        }

        //настройка параметров
        HikariConfig config = new HikariConfig();
        config.setDriverClassName(props.getProperty("db.driver"));
        config.setJdbcUrl(props.getProperty("db.url"));
        config.setUsername(props.getProperty("db.username"));
        config.setPassword(props.getProperty("db.password"));

        // Ограничения и тайм-ауты пула
        int poolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));
        config.setMaximumPoolSize(poolSize);
        config.setConnectionTimeout(30000); // 30 секунд ожидания свободного коннекта
        config.setIdleTimeout(600000);      // 10 минут простоя до очистки неактивного коннекта
        config.setMaxLifetime(1800000);     // 30 минут максимального жизненного цикла одного коннекта

        dataSource = new HikariDataSource(config);
        log.info("HikariCP успешно запущен. Пул на {} соединений к {}", poolSize, props.getProperty("db.url"));
    }

    //грамотное закрытие сессии при остановке томката
    public static synchronized void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            log.info("Пул HikariCP успешно закрыт");
        }
    }
}