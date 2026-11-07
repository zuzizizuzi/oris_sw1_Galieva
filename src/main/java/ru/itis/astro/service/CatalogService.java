package ru.itis.astro.service;

import ru.itis.astro.dto.MasterMatchDto;
import ru.itis.astro.model.AstroServiceItem;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.model.User;
import ru.itis.astro.repository.AstroServiceRepository;
import ru.itis.astro.repository.DestinyMatrixRepository;
import ru.itis.astro.repository.UserRepository;

import java.util.ArrayList;
import java.util.List;

public class CatalogService {

    private final AstroServiceRepository serviceRepository;
    private final UserRepository userRepository;
    private final DestinyMatrixRepository matrixRepository;
    private final AstroMatchingService matchingService;

    public CatalogService(AstroServiceRepository serviceRepository,
                          UserRepository userRepository,
                          DestinyMatrixRepository matrixRepository,
                          AstroMatchingService matchingService) {
        this.serviceRepository = serviceRepository;
        this.userRepository = userRepository;
        this.matrixRepository = matrixRepository;
        this.matchingService = matchingService;
    }

    public List<MasterMatchDto> getCatalogForUser(User currentUser) {
        List<AstroServiceItem> services = serviceRepository.findActiveServices();
        List<MasterMatchDto> catalogItems = new ArrayList<>();

        //Находим главную матрицу клиента для вычисления мэтчинга
        DestinyMatrix clientMatrix = null;
        //проверка на авторизированного пользователя
        if (currentUser != null) {
            List<DestinyMatrix> matrices = matrixRepository.findByUserId(currentUser.getId());
            if (!matrices.isEmpty()) {
                //первая сохраненная матрица клиента
                clientMatrix = matrices.get(0);
            }
        }

        for (AstroServiceItem item : services) {
            User master = userRepository.findById(item.getMasterId()).orElse(null);

            // Расчет совместимости (по умолчанию 50% для гостей)
            int matchPercent = 50;
            if (clientMatrix != null) {
                // В качестве аркана специализации берем ID аркана (приводим к диапазону 1-22)
                int resonantArcana = (int) (item.getSpecializationId() > 0 ? ((item.getSpecializationId() - 1) % 22) + 1 : 1);
                matchPercent = matchingService.calculateCompatibility(clientMatrix, resonantArcana);
            }

            catalogItems.add(new MasterMatchDto(item, master, matchPercent));
        }

        // Ранжируем каталог: сначала карточки с наивысшей совместимостью
        catalogItems.sort((a, b) -> Integer.compare(b.getMatchPercentage(), a.getMatchPercentage()));
        return catalogItems;
    }
}