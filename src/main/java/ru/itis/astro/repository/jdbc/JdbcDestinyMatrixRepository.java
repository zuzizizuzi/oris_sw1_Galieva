package ru.itis.astro.repository.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.mapper.DestinyMatrixMapper;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.repository.DestinyMatrixRepository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcDestinyMatrixRepository implements DestinyMatrixRepository {

    private static final Logger log = LoggerFactory.getLogger(JdbcDestinyMatrixRepository.class);

    private static final String SQL_INSERT =
            "INSERT INTO destiny_matrices (user_id, label, birth_date, portrait_arcana, talent_arcana, " +
                    "material_arcana, comfort_zone_arcana, karmic_tail_1, karmic_tail_2, karmic_tail_3) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id, calculated_at";

    private static final String SQL_FIND_BY_USER_ID =
            "SELECT id, user_id, label, birth_date, portrait_arcana, talent_arcana, material_arcana, " +
                    "comfort_zone_arcana, karmic_tail_1, karmic_tail_2, karmic_tail_3, calculated_at " +
                    "FROM destiny_matrices WHERE user_id = ? ORDER BY calculated_at DESC";

    private final DataSource dataSource;
    private final DestinyMatrixMapper matrixMapper = new DestinyMatrixMapper();

    public JdbcDestinyMatrixRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public DestinyMatrix save(DestinyMatrix matrix) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            if (matrix.getUserId() != null) {
                stmt.setLong(1, matrix.getUserId());
            } else {
                stmt.setNull(1, Types.BIGINT);
            }
            stmt.setString(2, matrix.getLabel());
            stmt.setDate(3, Date.valueOf(matrix.getBirthDate()));
            stmt.setInt(4, matrix.getPortraitArcana());
            stmt.setInt(5, matrix.getTalentArcana());
            stmt.setInt(6, matrix.getMaterialArcana());
            stmt.setInt(7, matrix.getComfortZoneArcana());
            stmt.setInt(8, matrix.getKarmicTail1());
            stmt.setInt(9, matrix.getKarmicTail2());
            stmt.setInt(10, matrix.getKarmicTail3());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    matrix.setId(rs.getLong("id"));
                    matrix.setCalculatedAt(rs.getTimestamp("calculated_at").toLocalDateTime());
                }
            }
            log.info("Матрица сохранена в БД с id={}", matrix.getId());
            return matrix;
        } catch (SQLException e) {
            log.error("Ошибка сохранения матрицы судьбы", e);
            throw new RuntimeException("Не удалось сохранить матрицу", e);
        }
    }

    @Override
    public List<DestinyMatrix> findByUserId(Long userId) {
        List<DestinyMatrix> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_USER_ID)) {

            stmt.setLong(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(matrixMapper.mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            log.error("Ошибка загрузки матриц пользователя id={}", userId, e);
            throw new RuntimeException("Ошибка чтения матриц", e);
        }
    }
}