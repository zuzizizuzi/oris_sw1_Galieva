package ru.itis.astro.repository.jdbс;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.repository.ArcanaRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class JdbcArcanaRepository implements ArcanaRepository {
    private static final Logger log = LoggerFactory.getLogger(JdbcArcanaRepository.class);
    private static final String SQL_FIND_ALL =
            "SELECT arcana_number, title, short_meaning FROM arcana_handbook";

    private final DataSource dataSource;

    public JdbcArcanaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Map<Integer, String[]> findAllDetails() {
        Map<Integer, String[]> map = new HashMap<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getInt("arcana_number"), new String[]{
                        rs.getString("title"),
                        rs.getString("short_meaning")
                });
            }
        } catch (SQLException e) {
            log.error("Ошибка загрузки справочника арканов", e);
        }
        return map;
    }
}