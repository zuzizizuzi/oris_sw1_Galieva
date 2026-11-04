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

    //рассчет матрицы судьбы
    public DestinyMatrix calculateMatrix(Long userId, String label, LocalDate birthDate) {
        if (birthDate == null) {
            throw new IllegalArgumentException("Дата рождения не может быть пустой");
        }

        //Портрет личности (День рождения)
        int portrait = reduceTo22(birthDate.getDayOfMonth());

        //Высшая суть и таланты (Месяц рождения)
        int talent = reduceTo22(birthDate.getMonthValue());

        //Материальная карма (Сумма цифр года рождения)
        int yearSum = 0;
        int tempYear = birthDate.getYear();
        while (tempYear > 0) {
            yearSum += tempYear % 10;
            tempYear /= 10;
        }
        int material = reduceTo22(yearSum);

        //Кармический хвост (Низ ромба: Сумма дня, месяца и года)
        int karmicBottom = reduceTo22(portrait + talent + material);

        //Зона комфорта души (Центр ромба: Сумма 4 вершин)
        int center = reduceTo22(portrait + talent + material + karmicBottom);

        //Узлы кармического хвоста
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