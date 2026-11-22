package ru.itis.astro.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.dto.MasterMatchDto;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.jdbc.JdbсUserRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private AstroServiceRepository serviceRepository;

    @Mock
    private JdbсUserRepository userRepository;

    @Mock
    private DestinyMatrixRepository matrixRepository;

    @Mock
    private AstroMatchingService matchingService;

    @InjectMocks
    private CatalogService catalogService;

    @Test
    @DisplayName("Каталог для гостя: возвращает список услуг с базовой совместимостью")
    void testGetCatalog_ForGuestUser() {
        AstroServiceItem item = new AstroServiceItem(
                1L, 2L, 1L, "Расклад Таро", "Описание",
                new BigDecimal("1500.00"), true, LocalDateTime.now()
        );
        User master = new User();
        master.setId(2L);
        master.setName("Мастер Анна");

        when(serviceRepository.findActiveServices()).thenReturn(List.of(item));
        when(userRepository.findById(2L)).thenReturn(Optional.of(master));
        //when(matchingService.calculateCompatibility(null, 1)).thenReturn(50);

        List<MasterMatchDto> result = catalogService.getCatalogForUser(null);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Расклад Таро", result.get(0).getService().getTitle());
        assertEquals(50, result.get(0).getMatchPercentage());

        verify(serviceRepository, times(1)).findActiveServices();
        verify(matrixRepository, never()).findByUserId(anyLong());
    }

    @Test
    @DisplayName("Каталог для авторизованного клиента: подтягивает матрицу и рассчитывает резонанс")
    void testGetCatalog_ForAuthorizedClient() {
        User client = new User();
        client.setId(10L);

        AstroServiceItem item = new AstroServiceItem(
                1L, 2L, 5L, "Разбор натальной карты", "Глубокий анализ",
                new BigDecimal("3000.00"), true, LocalDateTime.now()
        );
        User master = new User();
        master.setId(2L);
        master.setName("Астролог Марк");

        DestinyMatrix matrix = new DestinyMatrix();
        matrix.setUserId(10L);

        when(serviceRepository.findActiveServices()).thenReturn(List.of(item));
        when(userRepository.findById(2L)).thenReturn(Optional.of(master));
        when(matrixRepository.findByUserId(10L)).thenReturn(List.of(matrix));
        when(matchingService.calculateCompatibility(matrix, 5)).thenReturn(95);

        List<MasterMatchDto> result = catalogService.getCatalogForUser(client);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(95, result.get(0).getMatchPercentage());

        verify(matrixRepository, times(1)).findByUserId(10L);
        verify(matchingService, times(1)).calculateCompatibility(matrix, 5);
    }

    @Test
    @DisplayName("Пустой каталог: если активных услуг нет, возвращается пустой список")
    void testGetCatalog_EmptyList() {
        when(serviceRepository.findActiveServices()).thenReturn(Collections.emptyList());

        List<MasterMatchDto> result = catalogService.getCatalogForUser(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(serviceRepository, times(1)).findActiveServices();
    }
}