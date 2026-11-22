package ru.itis.astro.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.itis.astro.model.DestinyMatrix;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class MatrixCalculatorServiceTest {

    private MatrixCalculatorService calculator;
    private AstroMatchingService matcher;


    @BeforeEach
    void setUp() {
        calculator = new MatrixCalculatorService();
        matcher = new AstroMatchingService();
    }

    @Test
    @DisplayName("Числа <= 22 не должны изменяться")
    void testReduceTo22_NoReductionNeeded() {
        assertEquals(1, calculator.reduceTo22(1));
        assertEquals(7, calculator.reduceTo22(7));
        assertEquals(22, calculator.reduceTo22(22));
    }

    @Test
    @DisplayName("Числа > 22 должны сворачиваться в сумму цифр")
    void testReduceTo22_WithReduction() {
        // 23 -> 2 + 3 = 5
        assertEquals(5, calculator.reduceTo22(23));
        // 29 -> 2 + 9 = 11
        assertEquals(11, calculator.reduceTo22(29));
        // 31 -> 3 + 1 = 4
        assertEquals(4, calculator.reduceTo22(31));
    }

    @Test
    @DisplayName("Корректный расчет матрицы для даты 15.08.1990")
    void testCalculateMatrix_ValidDate() {
        LocalDate date = LocalDate.of(1990, 8, 15);
        DestinyMatrix matrix = calculator.calculateMatrix(1L, "Тестовая", date);

        assertNotNull(matrix);
        assertEquals(15, matrix.getPortraitArcana()); // 15
        assertEquals(8, matrix.getTalentArcana());    // 8
        // 1990 -> 1+9+9+0 = 19
        assertEquals(19, matrix.getMaterialArcana());

        // Все рассчитанные арканы обязаны быть в диапазоне от 1 до 22
        assertTrue(matrix.getComfortZoneArcana() >= 1 && matrix.getComfortZoneArcana() <= 22);
        assertTrue(matrix.getKarmicTail1() >= 1 && matrix.getKarmicTail1() <= 22);
    }

    @Test
    @DisplayName("Выброс исключения при передаче нулевой даты")
    void testCalculateMatrix_NullDateThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.calculateMatrix(1L, "Ошибка", null);
        });
    }

    @Test
    @DisplayName("Проверка алгоритма мэтчинга на совместимость")
    void testMatchingService_CompatibilityCalculation() {
        LocalDate date = LocalDate.of(1995, 5, 20);
        DestinyMatrix matrix = calculator.calculateMatrix(1L, "Тест", date);

        // Мэтчинг с арканом таланта (5 - Май) должен дать надбавку
        int compatibility = matcher.calculateCompatibility(matrix, 5);
        assertTrue(compatibility >= 60, "Совместимость с арканом таланта должна быть выше базовой");
    }
}