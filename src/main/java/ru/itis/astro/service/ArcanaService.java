package ru.itis.astro.service;

import ru.itis.astro.repository.ArcanaRepository;

import java.util.Map;

public class ArcanaService {

    private final ArcanaRepository arcanaRepository;

    public ArcanaService(ArcanaRepository arcanaRepository) {
        this.arcanaRepository = arcanaRepository;
    }

    public Map<Integer, String[]> getAllArcanaDetails() {
        return arcanaRepository.findAllDetails();
    }
}