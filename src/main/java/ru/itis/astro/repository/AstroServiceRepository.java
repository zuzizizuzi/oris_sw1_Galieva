package ru.itis.astro.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.model.AstroServiceItem;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AstroServiceRepository implements CrudRepository<AstroServiceItem, Long> {

    private static final Logger log = LoggerFactory.getLogger(AstroServiceRepository.class);

    private static final String SQL_INSERT =
            "INSERT INTO astro_services (master_id, specialization_id, title, description, price, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id, created_at";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, master_id, specialization_id, title, description, price, is_active, created_at " +
                    "FROM astro_services WHERE id = ?";

    private static final String SQL_FIND_ACTIVE =
            "SELECT id, master_id, specialization_id, title, description, price, is_active, created_at " +
                    "FROM astro_services WHERE is_active = TRUE ORDER BY created_at DESC";

    private static final String SQL_FIND_BY_MASTER_ID =
            "SELECT id, master_id, specialization_id, title, description, price, is_active, created_at " +
                    "FROM astro_services WHERE master_id = ? ORDER BY id DESC";

    private static final String SQL_UPDATE =
            "UPDATE astro_services SET specialization_id = ?, title = ?, description = ?, price = ?, is_active = ? " +
                    "WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM astro_services WHERE id = ?";

    private final DataSource dataSource;

    public AstroServiceRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public AstroServiceItem save(AstroServiceItem item) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setLong(1, item.getMasterId());
            stmt.setLong(2, item.getSpecializationId());
            stmt.setString(3, item.getTitle());
            stmt.setString(4, item.getDescription());
            stmt.setBigDecimal(5, item.getPrice());
            stmt.setBoolean(6, item.isActive());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    item.setId(rs.getLong("id"));
                    item.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
            log.info("Услуга создана: id={}, title='{}'", item.getId(), item.getTitle());
            return item;
        } catch (SQLException e) {
            log.error("Ошибка сохранения услуги", e);
            throw new RuntimeException("Не удалось сохранить услугу", e);
        }
    }

    @Override
    public Optional<AstroServiceItem> findById(Long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToItem(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            log.error("Ошибка поиска услуги id={}", id, e);
            throw new RuntimeException("Ошибка поиска услуги", e);
        }
    }

    @Override
    public List<AstroServiceItem> findAll() {
        return findActiveServices();
    }

    public List<AstroServiceItem> findActiveServices() {
        List<AstroServiceItem> items = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ACTIVE);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                items.add(mapRowToItem(rs));
            }
            return items;
        } catch (SQLException e) {
            log.error("Ошибка получения активных услуг", e);
            throw new RuntimeException("Ошибка чтения каталога", e);
        }
    }

    public List<AstroServiceItem> findByMasterId(Long masterId) {
        List<AstroServiceItem> items = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_MASTER_ID)) {

            stmt.setLong(1, masterId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRowToItem(rs));
                }
            }
            return items;
        } catch (SQLException e) {
            log.error("Ошибка получения услуг мастера id={}", masterId, e);
            throw new RuntimeException("Ошибка чтения услуг мастера", e);
        }
    }

    @Override
    public void update(AstroServiceItem item) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setLong(1, item.getSpecializationId());
            stmt.setString(2, item.getTitle());
            stmt.setString(3, item.getDescription());
            stmt.setBigDecimal(4, item.getPrice());
            stmt.setBoolean(5, item.isActive());
            stmt.setLong(6, item.getId());

            stmt.executeUpdate();
            log.info("Услуга id={} успешно обновлена", item.getId());
        } catch (SQLException e) {
            log.error("Ошибка при обновлении услуги id={}", item.getId(), e);
            throw new RuntimeException("Не удалось обновить услугу", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();
            log.info("Услуга id={} удалена", id);
        } catch (SQLException e) {
            log.error("Ошибка при удалении услуги id={}", id, e);
            throw new RuntimeException("Не удалось удалить услугу", e);
        }
    }

    private AstroServiceItem mapRowToItem(ResultSet rs) throws SQLException {
        AstroServiceItem item = new AstroServiceItem();
        item.setId(rs.getLong("id"));
        item.setMasterId(rs.getLong("master_id"));
        item.setSpecializationId(rs.getLong("specialization_id"));
        item.setTitle(rs.getString("title"));
        item.setDescription(rs.getString("description"));
        item.setPrice(rs.getBigDecimal("price"));
        item.setActive(rs.getBoolean("is_active"));
        item.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return item;
    }
}