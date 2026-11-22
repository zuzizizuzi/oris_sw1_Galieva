package ru.itis.astro.service;

import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.Order;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.OrderRepository;
import ru.itis.astro.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class MasterService {

    private final AstroServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public MasterService(AstroServiceRepository serviceRepository,
                         UserRepository userRepository,
                         OrderRepository orderRepository) {
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public List<AstroServiceItem> getMasterServices(Long masterId) {
        return serviceRepository.findByMasterId(masterId);
    }

    public List<Order> getIncomingOrders(Long masterId) {
        return orderRepository.findByMasterId(masterId);
    }

    public void createService(Long masterId, Long specializationId, String title, String description, BigDecimal price) {
        validateServiceData(specializationId, title, description, price);

        AstroServiceItem newItem = new AstroServiceItem(
                null,
                masterId,
                specializationId,
                title.trim(),
                description.trim(),
                price,
                true,
                LocalDateTime.now()
        );
        serviceRepository.save(newItem);
        userRepository.addMasterSpecialization(masterId, specializationId);
    }

    public void updateService(Long masterId, Long serviceId, Long specializationId, String title, String description, BigDecimal price) {
        validateServiceData(specializationId, title, description, price);

        AstroServiceItem item = getOwnedService(masterId, serviceId);
        item.setSpecializationId(specializationId);
        item.setTitle(title.trim());
        item.setDescription(description.trim());
        item.setPrice(price);
        serviceRepository.update(item);
        userRepository.addMasterSpecialization(masterId, specializationId);
    }

    public void toggleServiceStatus(Long masterId, Long serviceId) {
        AstroServiceItem item = getOwnedService(masterId, serviceId);
        item.setActive(!item.isActive());
        serviceRepository.update(item);
    }

    public void deleteService(Long masterId, Long serviceId) {
        getOwnedService(masterId, serviceId);
        serviceRepository.deleteById(serviceId);
    }

    public void replyToOrder(Long masterId, Long orderId, String responseText) {
        if (responseText == null || responseText.isBlank()) {
            throw new IllegalArgumentException("empty_fields");
        }
        boolean isMastersOrder = orderRepository.findByMasterId(masterId).stream()
                .anyMatch(order -> order.getId().equals(orderId));
        if (!isMastersOrder) {
            throw new SecurityException("Нет прав на ответ по чужой заявке");
        }
        orderRepository.updateStatusAndResponse(orderId, "COMPLETED", responseText.trim());
    }

    private AstroServiceItem getOwnedService(Long masterId, Long serviceId) {
        AstroServiceItem item = serviceRepository.findById(serviceId)
                .orElseThrow(() -> new IllegalArgumentException("Услуга не найдена"));
        if (!item.getMasterId().equals(masterId)) {
            throw new SecurityException("Нет прав на изменение чужой услуги");
        }
        return item;
    }

    private void validateServiceData(Long specializationId, String title, String description, BigDecimal price) {
        if (title == null || title.isBlank() || description == null || description.isBlank()) {
            throw new IllegalArgumentException("empty_fields");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("invalid_price");
        }
        if (specializationId == null || specializationId < 1 || specializationId > 22) {
            throw new IllegalArgumentException("invalid_specialization");
        }
    }
}