package ru.itis.astro.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DestinyMatrix {
    private Long id;
    private Long userId;
    private String label;
    private LocalDate birthDate;
    private int portraitArcana;
    private int talentArcana;
    private int materialArcana;
    private int comfortZoneArcana;
    private int karmicTail1;
    private int karmicTail2;
    private int karmicTail3;
    private LocalDateTime calculatedAt;

    public DestinyMatrix() {
    }

    public DestinyMatrix(Long id, Long userId, String label, LocalDate birthDate, int portraitArcana, int talentArcana, int materialArcana, int comfortZoneArcana, int karmicTail1, int karmicTail2, int karmicTail3, LocalDateTime calculatedAt) {
        this.id = id;
        this.userId = userId;
        this.label = label;
        this.birthDate = birthDate;
        this.portraitArcana = portraitArcana;
        this.talentArcana = talentArcana;
        this.materialArcana = materialArcana;
        this.comfortZoneArcana = comfortZoneArcana;
        this.karmicTail1 = karmicTail1;
        this.karmicTail2 = karmicTail2;
        this.karmicTail3 = karmicTail3;
        this.calculatedAt = calculatedAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public int getPortraitArcana() { return portraitArcana; }
    public void setPortraitArcana(int portraitArcana) { this.portraitArcana = portraitArcana; }

    public int getTalentArcana() { return talentArcana; }
    public void setTalentArcana(int talentArcana) { this.talentArcana = talentArcana; }

    public int getMaterialArcana() { return materialArcana; }
    public void setMaterialArcana(int materialArcana) { this.materialArcana = materialArcana; }

    public int getComfortZoneArcana() { return comfortZoneArcana; }
    public void setComfortZoneArcana(int comfortZoneArcana) { this.comfortZoneArcana = comfortZoneArcana; }

    public int getKarmicTail1() { return karmicTail1; }
    public void setKarmicTail1(int karmicTail1) { this.karmicTail1 = karmicTail1; }

    public int getKarmicTail2() { return karmicTail2; }
    public void setKarmicTail2(int karmicTail2) { this.karmicTail2 = karmicTail2; }

    public int getKarmicTail3() { return karmicTail3; }
    public void setKarmicTail3(int karmicTail3) { this.karmicTail3 = karmicTail3; }

    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}