package ru.itis.astro.repository;

import ru.itis.astro.model.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends CrudRepository<User, Long> {
    Optional<User> findByEmail(String email);
    void addMasterSpecialization(Long masterId, Long specializationId);
    List<Long> findSpecializationIdsByMaster(Long masterId);
}
