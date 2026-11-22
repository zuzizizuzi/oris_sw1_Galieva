package ru.itis.astro.service;

import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.model.Order;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.OrderRepository;

import java.util.List;
import java.util.Optional;

public class OrderService {

    private final AstroServiceRepository serviceRepository;
    private final OrderRepository orderRepository;
    private final DestinyMatrixRepository matrixRepository;
    private final MatrixCalculatorService calculatorService;

    public OrderService(AstroServiceRepository serviceRepository,
                        OrderRepository orderRepository,
                        DestinyMatrixRepository matrixRepository,
                        MatrixCalculatorService calculatorService) {
        this.serviceRepository = serviceRepository;
        this.orderRepository = orderRepository;
        this.matrixRepository = matrixRepository;
        this.calculatorService = calculatorService;
    }

    public Optional<AstroServiceItem> getServiceForOrder(long serviceId, User currentUser) {
        Optional<AstroServiceItem> serviceOpt = serviceRepository.findById(serviceId);
        if (serviceOpt.isEmpty() || !serviceOpt.get().isActive()) {
            return Optional.empty();
        }
        AstroServiceItem item = serviceOpt.get();
        if (currentUser != null && item.getMasterId().equals(currentUser.getId())) {
            throw new IllegalStateException("self_order");
        }
        return Optional.of(item);
    }

    public Order createOrder(User client, long serviceId, String questionRaw) {
        AstroServiceItem service = serviceRepository.findById(serviceId)
                .filter(AstroServiceItem::isActive)
                .orElseThrow(() -> new IllegalArgumentException("service_not_found"));

        if (service.getMasterId().equals(client.getId())) {
            throw new IllegalStateException("self_order");
        }
        if (questionRaw == null || questionRaw.isBlank()) {
            throw new IllegalArgumentException("empty_question");
        }

        List<DestinyMatrix> matrices = matrixRepository.findByUserId(client.getId());
        DestinyMatrix matrix = matrices.isEmpty()
                ? matrixRepository.save(calculatorService.calculateMatrix(
                client.getId(), "Моя Матрица", client.getBirthDate()))
                : matrices.get(0);

        Order order = new Order();
        order.setClientId(client.getId());
        order.setServiceId(service.getId());
        order.setMatrixId(matrix.getId());
        order.setPriceAtPurchase(service.getPrice());
        order.setClientQuestion(questionRaw.trim());
        order.setStatus("NEW");

        return orderRepository.save(order);
    }
}