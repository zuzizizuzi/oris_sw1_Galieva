package ru.itis.astro.service;

import ru.itis.astro.model.DestinyMatrix;
import java.time.LocalDate;

public class MatrixCalculatorService {

    //доп рассчет если число больше 22
    public int reduceTo22(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Число должно быть положительным: " + number);
        }
        while (number > 22) {
            int sum = 0;
            int temp = number;
            while (temp > 0) {
                sum += temp % 10;
                temp /= 10;
            }
            number = sum;
        }
        return number;
    }

    public DestinyMatrix calculateMatrix(Long userId, String label, LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Дата рождения не может быть пустой");
        }

        int portrait = reduceTo22(birthDate.getDayOfMonth());

        int talent = reduceTo22(birthDate.getMonthValue());

        int yearSum = 0;
        int tempYear = birthDate.getYear();
        while (tempYear > 0) {
            yearSum += tempYear % 10;
            tempYear /= 10;
        }
        int material = reduceTo22(yearSum);

        int karmicBottom = reduceTo22(portrait + talent + material);

        int center = reduceTo22(portrait + talent + material + karmicBottom);

        int karmicNode2 = reduceTo22(karmicBottom + center);
        int karmicNode3 = reduceTo22(karmicBottom + karmicNode2);

        DestinyMatrix matrix = new DestinyMatrix();
        matrix.setUserId(userId);
        matrix.setLabel(label != null && !label.isBlank() ? label : "Основная матрица");
        matrix.setBirthDate(birthDate);
        matrix.setPortraitArcana(portrait);
        matrix.setTalentArcana(talent);
        matrix.setMaterialArcana(material);
        matrix.setComfortZoneArcana(center);
        matrix.setKarmicTail1(karmicBottom);
        matrix.setKarmicTail2(karmicNode2);
        matrix.setKarmicTail3(karmicNode3);

        return matrix;
    }

}