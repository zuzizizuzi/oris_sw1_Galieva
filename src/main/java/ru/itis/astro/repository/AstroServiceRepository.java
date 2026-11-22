package ru.itis.astro.repository;

import ru.itis.astro.model.AstroServiceItem;

import java.util.List;

public interface AstroServiceRepository extends CrudRepository<AstroServiceItem, Long> {
    List<AstroServiceItem> findActiveServices();

    List<AstroServiceItem> findByMasterId(Long masterId);
}
