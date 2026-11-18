package ru.itis.astro.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ArcanaRepository {
    private static final Logger log = LoggerFactory.getLogger(ArcanaRepository.class);
    private static final String SQL_FIND_ALL =
            "SELECT arcana_number, title, short_meaning FROM arcana_handbook";

    private final DataSource dataSource;

    public ArcanaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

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