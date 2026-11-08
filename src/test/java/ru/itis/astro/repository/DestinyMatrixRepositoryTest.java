package ru.itis.astro.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.config.DatabaseConfig;
import ru.itis.astro.model.DestinyMatrix;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DestinyMatrixRepositoryTest {

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    @InjectMocks
    private DestinyMatrixRepository matrixRepository;

    @Test
    @DisplayName("findByUserId: чтение сохраненной матрицы пользователя")
    void testFindByUserId_ReturnsMatrixList() throws SQLException {
        try (MockedStatic<DatabaseConfig> mockedDb = mockStatic(DatabaseConfig.class)) {
            mockedDb.when(DatabaseConfig::getConnection).thenReturn(connection);

            when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
            when(preparedStatement.executeQuery()).thenReturn(resultSet);

            // Имитируем одну запись в выборке
            when(resultSet.next()).thenReturn(true, false);
            when(resultSet.getLong("id")).thenReturn(100L);
            when(resultSet.getLong("user_id")).thenReturn(1L);
            when(resultSet.getDate("birth_date")).thenReturn(Date.valueOf(LocalDate.of(2003, 5, 20)));
            when(resultSet.getInt("portrait_arcana")).thenReturn(20);
            when(resultSet.getInt("talent_arcana")).thenReturn(5);
            when(resultSet.getInt("year_arcana")).thenReturn(5);
            when(resultSet.getInt("center_arcana")).thenReturn(12);
            when(resultSet.getTimestamp("calculated_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

            List<DestinyMatrix> matrices = matrixRepository.findByUserId(1L);

            assertNotNull(matrices);
            assertEquals(1, matrices.size());
            assertEquals(20, matrices.get(0).getPortraitArcana());
            assertEquals(12, matrices.get(0).getComfortZoneArcana());

            verify(preparedStatement, times(1)).setLong(1, 1L);
            verify(preparedStatement, times(1)).executeQuery();
        }
    }

    @Test
    @DisplayName("save: сохранение рассчитанной матрицы с возвратом ID")
    void testSave_Success() throws SQLException {
        try (MockedStatic<DatabaseConfig> mockedDb = mockStatic(DatabaseConfig.class)) {
            mockedDb.when(DatabaseConfig::getConnection).thenReturn(connection);

            when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
            when(preparedStatement.executeQuery()).thenReturn(resultSet);

            when(resultSet.next()).thenReturn(true);
            when(resultSet.getLong("id")).thenReturn(42L);
            when(resultSet.getTimestamp("calculated_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

            DestinyMatrix matrixToSave = new DestinyMatrix();
            matrixToSave.setUserId(1L);
            matrixToSave.setBirthDate(LocalDate.of(1995, 8, 15));
            matrixToSave.setPortraitArcana(15);
            matrixToSave.setTalentArcana(8);
            matrixToSave.setComfortZoneArcana(7);

            DestinyMatrix savedMatrix = matrixRepository.save(matrixToSave);

            assertNotNull(savedMatrix);
            assertEquals(42L, savedMatrix.getId());
            assertNotNull(savedMatrix.getCalculatedAt());

            verify(preparedStatement, times(1)).executeQuery();
        }
    }
}