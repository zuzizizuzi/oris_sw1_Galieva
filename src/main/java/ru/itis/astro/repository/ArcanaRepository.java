package ru.itis.astro.repository;

import java.util.Map;

public interface ArcanaRepository {
    Map<Integer, String[]> findAllDetails();
}
