package ru.itis.astro.dto;

import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.User;

public class MasterMatchDto {
    private AstroServiceItem service;
    private User master;
    private int matchPercentage;

    public MasterMatchDto() {
    }

    public MasterMatchDto(AstroServiceItem service, User master, int matchPercentage) {
        this.service = service;
        this.master = master;
        this.matchPercentage = matchPercentage;
    }

    public AstroServiceItem getService() { return service; }
    public void setService(AstroServiceItem service) { this.service = service; }

    public User getMaster() { return master; }
    public void setMaster(User master) { this.master = master; }

    public int getMatchPercentage() { return matchPercentage; }
    public void setMatchPercentage(int matchPercentage) { this.matchPercentage = matchPercentage; }
}