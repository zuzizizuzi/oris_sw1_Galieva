package ru.itis.astro.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.model.User;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository implements CrudRepository<User, Long> {

    private static final Logger log = LoggerFactory.getLogger(UserRepository.class);

    private static final String SQL_INSERT =
            "INSERT INTO users (name, email, password_hash, role, birth_date, bio) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id, created_at";

    private static final String SQL_FIND_BY_ID =
            "SELECT id, name, email, password_hash, role, birth_date, bio, created_at FROM users WHERE id = ?";

    private static final String SQL_FIND_BY_EMAIL =
            "SELECT id, name, email, password_hash, role, birth_date, bio, created_at FROM users WHERE email = ?";

    private static final String SQL_FIND_ALL =
            "SELECT id, name, email, password_hash, role, birth_date, bio, created_at FROM users ORDER BY id";

    private static final String SQL_UPDATE =
            "UPDATE users SET name = ?, bio = ? WHERE id = ?";

    private static final String SQL_DELETE =
            "DELETE FROM users WHERE id = ?";

    private static final String SQL_ADD_MASTER_SPEC =
            "INSERT INTO master_specializations (master_id, specialization_id) VALUES (?, ?) ON CONFLICT DO NOTHING";

    private static final String SQL_FIND_SPEC_IDS_BY_MASTER =
            "SELECT specialization_id FROM master_specializations WHERE master_id = ?";

    private final DataSource dataSource;

    public UserRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public User save(User user) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPasswordHash());
            stmt.setString(4, user.getRole());
            stmt.setDate(5, Date.valueOf(user.getBirthDate()));
            stmt.setString(6, user.getBio());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user.setId(rs.getLong("id"));
                    user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
            log.info("Пользователь сохранен в БД: id={}, email={}", user.getId(), user.getEmail());
            return user;
        } catch (SQLException e) {
            log.error("Ошибка сохранения пользователя email={}", user.getEmail(), e);
            throw new RuntimeException("Не удалось сохранить пользователя", e);
        }
    }

    public Optional<User> findByEmail(String email) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_EMAIL)) {

            stmt.setString(1, email);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            log.error("Ошибка поиска пользователя по email={}", email, e);
            throw new RuntimeException("Ошибка поиска по email", e);
        }
    }

    @Override
    public Optional<User> findById(Long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_ID)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRowToUser(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            log.error("Ошибка поиска пользователя id={}", id, e);
            throw new RuntimeException("Ошибка поиска по id", e);
        }
    }

    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapRowToUser(rs));
            }
            return users;
        } catch (SQLException e) {
            log.error("Ошибка при получении всех пользователей", e);
            throw new RuntimeException("Ошибка чтения списка пользователей", e);
        }
    }

    @Override
    public void update(User user) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {

            stmt.setString(1, user.getName());
            stmt.setString(2, user.getBio());
            stmt.setLong(3, user.getId());

            stmt.executeUpdate();
            log.info("Данные пользователя id={} обновлены", user.getId());
        } catch (SQLException e) {
            log.error("Ошибка при обновлении пользователя id={}", user.getId(), e);
            throw new RuntimeException("Не удалось обновить пользователя", e);
        }
    }

    @Override
    public void deleteById(Long id) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_DELETE)) {

            stmt.setLong(1, id);
            stmt.executeUpdate();
            log.info("Пользователь id={} удален", id);
        } catch (SQLException e) {
            log.error("Ошибка при удалении пользователя id={}", id, e);
            throw new RuntimeException("Не удалось удалить пользователя", e);
        }
    }

    public void addMasterSpecialization(Long masterId, Long specializationId) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_ADD_MASTER_SPEC)) {
            stmt.setLong(1, masterId);
            stmt.setLong(2, specializationId);
            stmt.executeUpdate();
            log.info("Специализация id={} привязана к мастеру id={}", specializationId, masterId);
        } catch (SQLException e) {
            log.error("Ошибка привязки специализации {} к мастеру {}", specializationId, masterId, e);
            throw new RuntimeException("Ошибка сохранения специализации мастера", e);
        }
    }

    public List<Long> findSpecializationIdsByMaster(Long masterId) {
        List<Long> ids = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_SPEC_IDS_BY_MASTER)) {
            stmt.setLong(1, masterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong("specialization_id"));
                }
            }
            return ids;
        } catch (SQLException e) {
            log.error("Ошибка чтения специализаций мастера id={}", masterId, e);
            throw new RuntimeException("Ошибка чтения специализаций мастера", e);
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setBirthDate(rs.getDate("birth_date").toLocalDate());
        user.setBio(rs.getString("bio"));
        user.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return user;
    }
}