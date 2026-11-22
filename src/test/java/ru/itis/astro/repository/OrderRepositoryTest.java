package ru.itis.astro.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.model.Order;
import ru.itis.astro.repository.jdbс.JdbcOrderRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderRepositoryTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() throws SQLException {
        orderRepository = new JdbcOrderRepository(dataSource);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
    }

    @Test
    @DisplayName("save: сохранение заказа и получение сгенерированного ID")
    void testSave_Success() throws SQLException {
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("id")).thenReturn(15L);
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        Order order = new Order();
        order.setClientId(2L);
        order.setServiceId(10L);
        order.setMatrixId(7L);
        order.setPriceAtPurchase(new BigDecimal("2500.00"));
        order.setClientQuestion("Что ждёт в карьере?");
        order.setStatus("NEW");

        Order saved = orderRepository.save(order);

        assertNotNull(saved);
        assertEquals(15L, saved.getId());
        assertNotNull(saved.getCreatedAt());
        verify(preparedStatement, times(1)).setLong(1, 2L);
        verify(preparedStatement, times(1)).setLong(2, 10L);
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    @DisplayName("findByMasterId: получение списка входящих заявок мастера")
    void testFindByMasterId_ReturnsOrders() throws SQLException {
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getLong("id")).thenReturn(15L);
        when(resultSet.getLong("client_id")).thenReturn(2L);
        when(resultSet.getLong("service_id")).thenReturn(10L);
        when(resultSet.getLong("matrix_id")).thenReturn(7L);
        when(resultSet.getBigDecimal("price_at_purchase")).thenReturn(new BigDecimal("2500.00"));
        when(resultSet.getString("client_question")).thenReturn("Вопрос по финансам");
        when(resultSet.getString("master_response")).thenReturn(null);
        when(resultSet.getString("status")).thenReturn("NEW");
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        List<Order> orders = orderRepository.findByMasterId(5L);

        assertEquals(1, orders.size());
        assertEquals("Вопрос по финансам", orders.get(0).getClientQuestion());
        assertEquals("NEW", orders.get(0).getStatus());
        verify(preparedStatement, times(1)).setLong(1, 5L);
    }

    @Test
    @DisplayName("updateStatusAndResponse: сохранение ответа мастера и смена статуса")
    void testUpdateStatusAndResponse_Success() throws SQLException {
        when(preparedStatement.executeUpdate()).thenReturn(1);

        orderRepository.updateStatusAndResponse(15L, "COMPLETED", "Подробный разбор готов");

        verify(preparedStatement, times(1)).setString(1, "Подробный разбор готов");
        verify(preparedStatement, times(1)).setString(2, "COMPLETED");
        verify(preparedStatement, times(1)).setLong(3, 15L);
        verify(preparedStatement, times(1)).executeUpdate();
    }
}