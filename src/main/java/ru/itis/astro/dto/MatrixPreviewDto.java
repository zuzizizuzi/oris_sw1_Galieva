package ru.itis.astro.dto;

public class MatrixPreviewDto {
    private int portraitArcana;
    private int talentArcana;
    private int materialArcana;
    private int comfortZoneArcana;

    public MatrixPreviewDto() {}

    public MatrixPreviewDto(int portraitArcana, int talentArcana, int materialArcana, int comfortZoneArcana) {
        this.portraitArcana = portraitArcana;
        this.talentArcana = talentArcana;
        this.materialArcana = materialArcana;
        this.comfortZoneArcana = comfortZoneArcana;
    }

    public int getPortraitArcana() { return portraitArcana; }
    public void setPortraitArcana(int portraitArcana) { this.portraitArcana = portraitArcana; }

    public int getTalentArcana() { return talentArcana; }
    public void setTalentArcana(int talentArcana) { this.talentArcana = talentArcana; }

    public int getMaterialArcana() { return materialArcana; }
    public void setMaterialArcana(int materialArcana) { this.materialArcana = materialArcana; }

    public int getComfortZoneArcana() { return comfortZoneArcana; }
    public void setComfortZoneArcana(int comfortZoneArcana) { this.comfortZoneArcana = comfortZoneArcana; }
}