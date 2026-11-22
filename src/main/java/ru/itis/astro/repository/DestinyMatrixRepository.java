package ru.itis.astro.repository;

import ru.itis.astro.model.DestinyMatrix;

import java.util.List;

public interface DestinyMatrixRepository {
    DestinyMatrix save(DestinyMatrix matrix);

    List<DestinyMatrix> findByUserId(Long userId);
}
