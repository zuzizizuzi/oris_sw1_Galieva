package ru.itis.astro.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.itis.astro.dto.MatrixPreviewDto;
import ru.itis.astro.model.DestinyMatrix;
import ru.itis.astro.repository.ArcanaRepository;
import ru.itis.astro.service.MatrixCalculatorService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Map;

@WebServlet("/api/matrix/calculate")
public class MatrixAjaxServlet extends HttpServlet {

    private MatrixCalculatorService calculatorService;
    private ArcanaRepository arcanaRepository;
    private ObjectMapper objectMapper;

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.calculatorService = (MatrixCalculatorService) config.getServletContext().getAttribute("matrixCalculatorService");
        this.arcanaRepository = (ArcanaRepository) config.getServletContext().getAttribute("arcanaRepository");
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String birthDateStr = req.getParameter("birthDate");
        resp.setContentType("application/json;charset=UTF-8");

        if (birthDateStr == null || birthDateStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Дата рождения не передана\"}");
            return;
        }

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr.trim());
            DestinyMatrix matrix = calculatorService.calculateMatrix(null, "Preview", birthDate);

            Map<Integer, String[]> handbook = arcanaRepository.findAllDetails();

            MatrixPreviewDto dto = new MatrixPreviewDto();
            dto.setPortraitArcana(matrix.getPortraitArcana());
            dto.setPortraitTitle(handbook.getOrDefault(matrix.getPortraitArcana(), new String[]{"Аркан " + matrix.getPortraitArcana(), ""})[0]);
            dto.setPortraitMeaning(handbook.getOrDefault(matrix.getPortraitArcana(), new String[]{"", ""})[1]);

            dto.setTalentArcana(matrix.getTalentArcana());
            dto.setTalentTitle(handbook.getOrDefault(matrix.getTalentArcana(), new String[]{"Аркан " + matrix.getTalentArcana(), ""})[0]);
            dto.setTalentMeaning(handbook.getOrDefault(matrix.getTalentArcana(), new String[]{"", ""})[1]);

            dto.setMaterialArcana(matrix.getMaterialArcana());
            dto.setMaterialTitle(handbook.getOrDefault(matrix.getMaterialArcana(), new String[]{"Аркан " + matrix.getMaterialArcana(), ""})[0]);
            dto.setMaterialMeaning(handbook.getOrDefault(matrix.getMaterialArcana(), new String[]{"", ""})[1]);

            dto.setComfortZoneArcana(matrix.getComfortZoneArcana());
            dto.setComfortZoneTitle(handbook.getOrDefault(matrix.getComfortZoneArcana(), new String[]{"Аркан " + matrix.getComfortZoneArcana(), ""})[0]);
            dto.setComfortZoneMeaning(handbook.getOrDefault(matrix.getComfortZoneArcana(), new String[]{"", ""})[1]);

            resp.getWriter().write(objectMapper.writeValueAsString(dto));

        } catch (DateTimeParseException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\":\"Некорректный формат даты\"}");
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Ошибка расчета матрицы\"}");
        }
    }
}