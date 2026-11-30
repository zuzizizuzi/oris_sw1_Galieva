package ru.itis.astro.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.model.Order;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.OrderRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private AstroServiceRepository serviceRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DestinyMatrixRepository matrixRepository;

    @Mock
    private MatrixCalculatorService calculatorService;

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("createOrder: успешно оформляет заказ с существующей матрицей клиента")
    void testCreateOrder_Success() {
        User client = new User();
        client.setId(2L);
        client.setBirthDate(LocalDate.of(2000, 5, 15));

        AstroServiceItem service = new AstroServiceItem(
                10L, 5L, 1L, "Расклад", "Описание", new BigDecimal("2000.00"), true, LocalDateTime.now()
        );
        DestinyMatrix matrix = new DestinyMatrix();
        matrix.setId(30L);

        when(serviceRepository.findById(10L)).thenReturn(Optional.of(service));
        when(matrixRepository.findByUserId(2L)).thenReturn(List.of(matrix));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        Order created = orderService.createOrder(client, 10L, "  Когда ждать повышения?  ");

        assertNotNull(created);
        assertEquals(2L, created.getClientId());
        assertEquals(10L, created.getServiceId());
        assertEquals(30L, created.getMatrixId());
        assertEquals("Когда ждать повышения?", created.getClientQuestion());
        assertEquals("NEW", created.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("createOrder: запрещает мастеру заказывать собственную услугу")
    void testCreateOrder_SelfOrderThrows() {
        User master = new User();
        master.setId(5L);

        AstroServiceItem ownService = new AstroServiceItem(
                10L, 5L, 1L, "Моя услуга", "Описание", new BigDecimal("2000.00"), true, LocalDateTime.now()
        );
        when(serviceRepository.findById(10L)).thenReturn(Optional.of(ownService));

        assertThrows(IllegalStateException.class, () ->
                orderService.createOrder(master, 10L, "Тестовый вопрос")
        );
        verify(orderRepository, never()).save(any());
    }

    @Test
    @DisplayName("createOrder: отклоняет вопрос из одних пробелов")
    void testCreateOrder_BlankQuestionThrows() {
        User client = new User();
        client.setId(2L);

        AstroServiceItem service = new AstroServiceItem(
                10L, 5L, 1L, "Расклад", "Описание", new BigDecimal("2000.00"), true, LocalDateTime.now()
        );
        when(serviceRepository.findById(10L)).thenReturn(Optional.of(service));

        assertThrows(IllegalArgumentException.class, () ->
                orderService.createOrder(client, 10L, "    ")
        );
        verify(orderRepository, never()).save(any());
    }
}