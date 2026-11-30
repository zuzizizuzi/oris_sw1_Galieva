package ru.itis.astro.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.Order;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.OrderRepository;
import ru.itis.astro.repository.UserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MasterServiceTest {

    @Mock
    private AstroServiceRepository serviceRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private MasterService masterService;

    @Test
    @DisplayName("createService: сохраняет услугу и фиксирует специализацию мастера в M2M")
    void testCreateService_Success() {
        masterService.createService(5L, 10L, "  Разбор матрицы  ", "  Полный анализ  ", new BigDecimal("2500.00"));

        verify(serviceRepository, times(1)).save(any(AstroServiceItem.class));
        verify(userRepository, times(1)).addMasterSpecialization(5L, 10L);
    }

    @Test
    @DisplayName("createService: выбрасывает исключение при пустых пробелах в названии")
    void testCreateService_EmptyFieldsThrows() {
        assertThrows(IllegalArgumentException.class, () ->
                masterService.createService(5L, 10L, "   ", "Описание", new BigDecimal("1000.00"))
        );
        verify(serviceRepository, never()).save(any());
    }

    @Test
    @DisplayName("toggleServiceStatus: инвертирует статус активности своей услуги")
    void testToggleServiceStatus_Success() {
        AstroServiceItem item = new AstroServiceItem(
                1L, 5L, 10L, "Таро", "Описание", new BigDecimal("1500.00"), true, LocalDateTime.now()
        );
        when(serviceRepository.findById(1L)).thenReturn(Optional.of(item));

        masterService.toggleServiceStatus(5L, 1L);

        assertFalse(item.isActive());
        verify(serviceRepository, times(1)).update(item);
    }

    @Test
    @DisplayName("deleteService: блокирует удаление чужой услуги (защита от IDOR)")
    void testDeleteService_ForeignMasterThrowsSecurityException() {
        AstroServiceItem foreignItem = new AstroServiceItem(
                1L, 99L, 10L, "Чужая услуга", "Описание", new BigDecimal("1500.00"), true, LocalDateTime.now()
        );
        when(serviceRepository.findById(1L)).thenReturn(Optional.of(foreignItem));

        assertThrows(SecurityException.class, () -> masterService.deleteService(5L, 1L));
        verify(serviceRepository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("replyToOrder: сохраняет ответ мастера и переводит заявку в COMPLETED")
    void testReplyToOrder_Success() {
        Order order = new Order();
        order.setId(7L);
        when(orderRepository.findByMasterId(5L)).thenReturn(List.of(order));

        masterService.replyToOrder(5L, 7L, "  Ваш разбор готов  ");

        verify(orderRepository, times(1)).updateStatusAndResponse(7L, "COMPLETED", "Ваш разбор готов");
    }
}