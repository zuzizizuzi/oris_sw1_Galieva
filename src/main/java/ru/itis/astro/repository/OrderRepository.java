package ru.itis.astro.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.itis.astro.model.Order;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderRepository {
    private static final Logger log = LoggerFactory.getLogger(OrderRepository.class);

    private static final String SQL_INSERT =
            "INSERT INTO orders (client_id, service_id, matrix_id, price_at_purchase, client_question, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?) RETURNING id, created_at";

    private static final String SQL_FIND_BY_CLIENT_ID =
            "SELECT * FROM orders WHERE client_id = ? ORDER BY created_at DESC";

    private static final String SQL_FIND_BY_MASTER_ID =
            "SELECT o.id, o.client_id, o.service_id, o.matrix_id, o.price_at_purchase, " +
                    "o.client_question, o.master_response, o.status, o.created_at " +
                    "FROM orders o " +
                    "JOIN astro_services s ON o.service_id = s.id " +
                    "WHERE s.master_id = ? " +
                    "ORDER BY o.created_at DESC";

    private  static final String SQL_UPDATE_RESPONSE =
            "UPDATE orders SET master_response = ?, status = ? WHERE id = ?";

    private final DataSource dataSource;

    public OrderRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Order save(Order order) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {

            stmt.setLong(1, order.getClientId());
            stmt.setLong(2, order.getServiceId());
            stmt.setLong(3, order.getMatrixId());
            stmt.setBigDecimal(4, order.getPriceAtPurchase());
            stmt.setString(5, order.getClientQuestion());
            stmt.setString(6, order.getStatus() != null ? order.getStatus() : "NEW");

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    order.setId(rs.getLong("id"));
                    order.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                }
            }
            return order;
        } catch (SQLException e) {
            log.error("Ошибка сохранения заказа клиента id={}", order.getClientId(), e);
            throw new RuntimeException("Не удалось оформить заказ", e);
        }
    }

    public List<Order> findByClientId(Long clientId) {
        List<Order> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_CLIENT_ID)) {
            stmt.setLong(1, clientId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getLong("id"));
                    o.setClientId(rs.getLong("client_id"));
                    o.setServiceId(rs.getLong("service_id"));
                    o.setMatrixId(rs.getLong("matrix_id"));
                    o.setPriceAtPurchase(rs.getBigDecimal("price_at_purchase"));
                    o.setClientQuestion(rs.getString("client_question"));
                    o.setMasterResponse(rs.getString("master_response"));
                    o.setStatus(rs.getString("status"));
                    o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(o);
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка получения заказов клиента id={}", clientId, e);
            throw new RuntimeException("Ошибка чтения заказов", e);
        }
        return list;
    }

    public  List<Order> findByMasterId(Long masterId) {
        List<Order> list = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_FIND_BY_MASTER_ID)) {
            stmt.setLong(1, masterId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.setId(rs.getLong("id"));
                    o.setClientId(rs.getLong("client_id"));
                    o.setServiceId(rs.getLong("service_id"));
                    o.setMatrixId(rs.getLong("matrix_id"));
                    o.setPriceAtPurchase(rs.getBigDecimal("price_at_purchase"));
                    o.setClientQuestion(rs.getString("client_question"));
                    o.setMasterResponse(rs.getString("master_response"));
                    o.setStatus(rs.getString("status"));
                    o.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                    list.add(o);
                }
            }
        } catch (SQLException e) {
            log.error("Ошибка получения заказов для мастера id={}", masterId, e);
            throw new RuntimeException("Ошибка чтения заказов", e);
        }
        return list;
    }
    public void updateStatusAndResponse(Long orderId, String status, String response) {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE_RESPONSE)) {
            stmt.setString(1, response);
            stmt.setString(2, status);
            stmt.setLong(3, orderId);
            stmt.executeUpdate();
            log.info("Заказ id={} обновлён: статус={}", orderId, status);
        } catch (SQLException e) {
            log.error("Ошибка обновления заказа id={}", orderId, e);
            throw new RuntimeException("Не удалось обновить статус заказа", e);
        }
    }
}