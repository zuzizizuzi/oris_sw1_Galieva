package ru.itis.astro.repository;

import ru.itis.astro.model.Order;

import java.util.List;

public interface OrderRepository {
    Order save(Order order);

    List<Order> findByClientId(Long clientId);

    List<Order> findByMasterId(Long masterId);

    void updateStatusAndResponse(Long orderId, String status, String response);
}
