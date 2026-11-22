package ru.itis.astro.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.repository.jdbс.JdbcAstroServiceRepository;

import javax.sql.DataSource;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AstroServiceRepositoryTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private JdbcAstroServiceRepository astroServiceRepository;

    @BeforeEach
    void setUp() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        astroServiceRepository = new JdbcAstroServiceRepository(dataSource);
    }

    @Test
    @DisplayName("findActiveServices: чтение списка активных услуг из ResultSet")
    void testFindActiveServices() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getLong("id")).thenReturn(10L);
        when(resultSet.getLong("master_id")).thenReturn(2L);
        when(resultSet.getLong("specialization_id")).thenReturn(1L);
        when(resultSet.getString("title")).thenReturn("Расклад Таро");
        when(resultSet.getString("description")).thenReturn("Прогноз на будущее");
        when(resultSet.getBigDecimal("price")).thenReturn(new BigDecimal("1500.00"));
        when(resultSet.getBoolean("is_active")).thenReturn(true);
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        List<AstroServiceItem> services = astroServiceRepository.findActiveServices();

        assertNotNull(services);
        assertEquals(1, services.size());
        assertEquals("Расклад Таро", services.get(0).getTitle());
        assertEquals(new BigDecimal("1500.00"), services.get(0).getPrice());

        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    @DisplayName("deleteById: корректная передача ID при удалении записи")
    void testDeleteById() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeUpdate()).thenReturn(1);

        astroServiceRepository.deleteById(10L);

        verify(preparedStatement, times(1)).setLong(1, 10L);
        verify(preparedStatement, times(1)).executeUpdate();
    }
}