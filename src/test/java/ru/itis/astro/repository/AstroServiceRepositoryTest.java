package ru.itis.astro.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.config.DatabaseConfig;
import ru.itis.astro.model.AstroServiceItem;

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
class AstroServiceRepositoryTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private AstroServiceRepository astroServiceRepository;

    @Test
    @DisplayName("findActiveServices: чтение списка активных услуг из ResultSet")
    void testFindActiveServices() throws SQLException {
        try (MockedStatic<DatabaseConfig> mockedDb = mockStatic(DatabaseConfig.class)) {
            mockedDb.when(DatabaseConfig::getConnection).thenReturn(connection);

            when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
            when(preparedStatement.executeQuery()).thenReturn(resultSet);

            // Имитируем чтение одной строки и завершение: true -> false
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
    }

    @Test
    @DisplayName("deleteById: корректная передача ID при удалении записи")
    void testDeleteById() throws SQLException {
        try (MockedStatic<DatabaseConfig> mockedDb = mockStatic(DatabaseConfig.class)) {
            mockedDb.when(DatabaseConfig::getConnection).thenReturn(connection);

            when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
            when(preparedStatement.executeUpdate()).thenReturn(1);

            astroServiceRepository.deleteById(10L);

            // Проверяем, что в SQL DELETE был передан именно ID = 10L
            verify(preparedStatement, times(1)).setLong(1, 10L);
            verify(preparedStatement, times(1)).executeUpdate();
        }
    }
}