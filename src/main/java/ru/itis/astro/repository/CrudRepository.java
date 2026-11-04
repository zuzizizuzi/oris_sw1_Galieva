package ru.itis.astro.repository;

import java.util.List;
import java.util.Optional;

//обобщенный шаблон типов
public interface CrudRepository<T, ID> {
    T save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    void update(T entity);
    void deleteById(ID id);
}