package ru.itis.astro.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.itis.astro.repository.ArcanaRepository;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArcanaServiceTest {

    @Mock
    private ArcanaRepository arcanaRepository;

    @InjectMocks
    private ArcanaService arcanaService;

    @Test
    @DisplayName("getAllArcanaDetails: делегирует получение справочника арканов в репозиторий")
    void testGetAllArcanaDetails_Success() {
        Map<Integer, String[]> expected = Map.of(
                1, new String[]{"Маг", "Энергия инициативы и творчества"}
        );
        when(arcanaRepository.findAllDetails()).thenReturn(expected);

        Map<Integer, String[]> actual = arcanaService.getAllArcanaDetails();

        assertEquals(1, actual.size());
        assertEquals("Маг", actual.get(1)[0]);
        verify(arcanaRepository, times(1)).findAllDetails();
    }
}