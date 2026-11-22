package ru.itis.astro.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.jdbc.JdbсUserRepository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserRepositoryTest {

    @Mock
    private DataSource dataSource;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement preparedStatement;

    @Mock
    private ResultSet resultSet;

    private UserRepository userRepository;

    @BeforeEach
    void setUp() throws SQLException {
        when(dataSource.getConnection()).thenReturn(connection);
        userRepository = new JdbсUserRepository(dataSource);
    }

    @Test
    @DisplayName("findByEmail: успешный поиск и корректный маппинг из ResultSet")
    void testFindByEmail_Success() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);

        when(resultSet.next()).thenReturn(true);
        when(resultSet.getLong("id")).thenReturn(1L);
        when(resultSet.getString("name")).thenReturn("Анастасия");
        when(resultSet.getString("email")).thenReturn("anastas_super@mail.ru");
        when(resultSet.getString("password_hash")).thenReturn("hash123");
        when(resultSet.getString("role")).thenReturn("CLIENT");
        when(resultSet.getDate("birth_date")).thenReturn(Date.valueOf(LocalDate.of(2003, 5, 20)));
        when(resultSet.getString("bio")).thenReturn("Студентка");
        when(resultSet.getTimestamp("created_at")).thenReturn(Timestamp.valueOf(LocalDateTime.now()));

        Optional<User> result = userRepository.findByEmail("anastas_super@mail.ru");

        assertTrue(result.isPresent());
        assertEquals("Анастасия", result.get().getName());
        assertEquals("anastas_super@mail.ru", result.get().getEmail());

        verify(preparedStatement, times(1)).setString(1, "anastas_super@mail.ru");
        verify(preparedStatement, times(1)).executeQuery();
    }

    @Test
    @DisplayName("findByEmail: пользователь не найден (ResultSet пустой)")
    void testFindByEmail_NotFound() throws SQLException {
        when(connection.prepareStatement(anyString())).thenReturn(preparedStatement);
        when(preparedStatement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);

        Optional<User> result = userRepository.findByEmail("unknown@mail.ru");

        assertFalse(result.isPresent());
        verify(preparedStatement, times(1)).setString(1, "unknown@mail.ru");
    }
}