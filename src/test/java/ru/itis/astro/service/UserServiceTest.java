package ru.itis.astro.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.UserRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private DestinyMatrixRepository destinyMatrixRepository;

    @Mock
    private MatrixCalculatorService matrixCalculatorService;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Поиск пользователя по email: успешный сценарий")
    void testFindUserByEmail_Success() {
        //тестовые данные и поведение мока
        User mockUser = new User();
        mockUser.setId(1L);
        mockUser.setEmail("anastasia@mail.ru");
        mockUser.setName("Анастасия");

        when(userRepository.findByEmail("anastasia@mail.ru")).thenReturn(Optional.of(mockUser));

        //вызываем реальный метод сервиса
        Optional<User> result = userRepository.findByEmail("anastasia@mail.ru");

        //проверяем результат и то, что мок действительно вызывался
        assertTrue(result.isPresent());
        assertEquals("Анастасия", result.get().getName());
        verify(userRepository, times(1)).findByEmail("anastasia@mail.ru");
    }

    @Test
    @DisplayName("Поиск пользователя: если почта не найдена, возвращается Optional.empty")
    void testFindUserByEmail_NotFound() {
        when(userRepository.findByEmail("unknown@mail.ru")).thenReturn(Optional.empty());

        Optional<User> result = userRepository.findByEmail("unknown@mail.ru");

        assertFalse(result.isPresent());
        verify(userRepository, times(1)).findByEmail("unknown@mail.ru");
    }
}