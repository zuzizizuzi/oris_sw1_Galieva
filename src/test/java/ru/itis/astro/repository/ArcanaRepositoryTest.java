package ru.itis.astro.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.repository.jdbс.JdbcArcanaRepository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArcanaRepositoryTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private ArcanaRepository arcanaRepository;

    @BeforeEach
    void setUp() {
        arcanaRepository = new JdbcArcanaRepository(dataSource);
    }

    @Test
    @DisplayName("findAllDetails: успешная загрузка справочника арканов в Map")
    void testFindAllDetails_Success() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getInt("arcana_number")).thenReturn(1, 2);
        when(resultSet.getString("title")).thenReturn("Маг", "Верховная Жрица");
        when(resultSet.getString("short_meaning")).thenReturn(
                "Лидерство, инициатива, сила мысли и мастерство",
                "Интуиция, тайные знания, дипломатия и эмпатия"
        );

        Map<Integer, String[]> result = arcanaRepository.findAllDetails();

        assertEquals(2, result.size());
        assertArrayEquals(
                new String[]{"Маг", "Лидерство, инициатива, сила мысли и мастерство"},
                result.get(1)
        );
        assertArrayEquals(
                new String[]{"Верховная Жрица", "Интуиция, тайные знания, дипломатия и эмпатия"},
                result.get(2)
        );
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    @DisplayName("findAllDetails: пустая таблица возвращает пустую Map")
    void testFindAllDetails_EmptyTable() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Map<Integer, String[]> result = arcanaRepository.findAllDetails();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    @DisplayName("findAllDetails: при SQLException не падает и возвращает пустую Map")
    void testFindAllDetails_SqlExceptionReturnsEmptyMap() throws SQLException {
        when(dataSource.getConnection()).thenThrow(new SQLException("БД недоступна"));

        Map<Integer, String[]> result = arcanaRepository.findAllDetails();

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}