package ru.itis.astro.service;

import ru.itis.astro.model.DestinyMatrix;

public class AstroMatchingService {

    //вычисление процента совместимости
    public int calculateCompatibility(DestinyMatrix clientMatrix, int masterSpecializationArcana) {
        if (clientMatrix == null) {
            return 50; // Базовое нейтральное значение для неавторизованного пользователя
        }

        int score = 40; // Стартовый порог

        // Прямое совпадение с центром (зоной комфорта) дает максимальный резонанс (+35%)
        if (clientMatrix.getComfortZoneArcana() == masterSpecializationArcana) {
            score += 35;
        }

        // Совпадение с талантом или портретом (+20%)
        if (clientMatrix.getTalentArcana() == masterSpecializationArcana ||
                clientMatrix.getPortraitArcana() == masterSpecializationArcana) {
            score += 20;
        }

        // Проработка кармического хвоста (+15%)
        if (clientMatrix.getKarmicTail1() == masterSpecializationArcana ||
                clientMatrix.getKarmicTail2() == masterSpecializationArcana ||
                clientMatrix.getKarmicTail3() == masterSpecializationArcana) {
            score += 15;
        }

        return Math.min(score, 100);
    }
}