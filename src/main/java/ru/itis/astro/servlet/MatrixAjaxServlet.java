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
import ru.itis.astro.service.MatrixCalculatorService;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/api/matrix/calculate")
public class MatrixAjaxServlet extends HttpServlet {

    private MatrixCalculatorService matrixCalculatorService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void init(ServletConfig config) throws ServletException {
        super.init(config);
        this.matrixCalculatorService = (MatrixCalculatorService) config.getServletContext().getAttribute("matrixCalculatorService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String birthDateStr = req.getParameter("birthDate");
        resp.setContentType("application/json; charset=UTF-8");

        if (birthDateStr == null || birthDateStr.isBlank()) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Параметр birthDate обязателен\"}");
            return;
        }

        try {
            LocalDate birthDate = LocalDate.parse(birthDateStr);
            //расчет без сохранения в БД (гостевой превью-расчет)
            DestinyMatrix matrix = matrixCalculatorService.calculateMatrix(null, "Превью", birthDate);

            MatrixPreviewDto dto = new MatrixPreviewDto(
                    matrix.getPortraitArcana(),
                    matrix.getTalentArcana(),
                    matrix.getMaterialArcana(),
                    matrix.getComfortZoneArcana()
            );

            resp.setStatus(HttpServletResponse.SC_OK);
            objectMapper.writeValue(resp.getWriter(), dto);

        } catch (DateTimeParseException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write("{\"error\": \"Неверный формат даты YYYY-MM-DD\"}");
        }
    }
}