package ru.itis.astro.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.itis.astro.model.DestinyMatrix;

import static org.junit.jupiter.api.Assertions.*;

class AstroMatchingServiceTest {

    private AstroMatchingService matchingService;

    @BeforeEach
    void setUp() {
        matchingService = new AstroMatchingService();
    }

    @Test
    @DisplayName("Гостевой запрос (матрица null) возвращает базовые 50%")
    void testCalculateCompatibility_NullMatrixReturnsDefault() {
        int score = matchingService.calculateCompatibility(null, 5);
        assertEquals(50, score);
    }

    @Test
    @DisplayName("Совпадение со сферой комфорта дает максимальный прирост")
    void testCalculateCompatibility_ComfortZoneMatch() {
        DestinyMatrix matrix = new DestinyMatrix();
        matrix.setComfortZoneArcana(7);
        matrix.setTalentArcana(1);
        matrix.setKarmicTail1(3);

        int score = matchingService.calculateCompatibility(matrix, 7);
        assertTrue(score >= 75, "Совпадение по зоне комфорта должно давать высокий процент");
    }

    @Test
    @DisplayName("Процент совместимости не должен превышать 100%")
    void testCalculateCompatibility_NeverExceeds100() {
        DestinyMatrix matrix = new DestinyMatrix();
        matrix.setComfortZoneArcana(10);
        matrix.setTalentArcana(10);
        matrix.setKarmicTail1(10);

        int score = matchingService.calculateCompatibility(matrix, 10);
        assertTrue(score <= 100);
    }
}