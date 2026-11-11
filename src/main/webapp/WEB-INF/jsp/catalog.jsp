<%--
  Created by IntelliJ IDEA.
  User: Surface
  Date: 09.11.2026
  Time: 19:47
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Каталог услуг">
    <h1 class="page-title">Реестр астрологических услуг</h1>
    <p class="page-caption">Ранжирование специалистов на базе персонального астрологического резонанса</p>

    <!-- Блок интерактивного калькулятора матрицы -->
    <section class="calc-section" style="margin-bottom: 40px;">
        <div class="calc-wrapper">
            <!-- Форма ввода даты -->
            <div>
                <div class="form-group">
                    <label for="birthDateInput">Дата рождения для калибровки</label>
                    <input type="date" id="birthDateInput" class="form-input" value="2000-01-01">
                </div>
                <button type="button" id="calcBtn" class="btn-primary btn-calc">Рассчитать узлы</button>
            </div>

            <!-- Сетка из 4 ячеек узлов матрицы -->
            <div>
                <div class="nodes-grid">
                    <div class="node-box">
                        <span class="node-label">Портрет</span>
                        <div id="nodePortrait" class="node-value">—</div>
                        <div id="titlePortrait" class="node-title"></div>
                    </div>

                    <div class="node-box">
                        <span class="node-label">Таланты</span>
                        <div id="nodeTalent" class="node-value">—</div>
                        <div id="titleTalent" class="node-title"></div>
                    </div>

                    <div class="node-box">
                        <span class="node-label">Материя</span>
                        <div id="nodeMaterial" class="node-value">—</div>
                        <div id="titleMaterial" class="node-title"></div>
                    </div>

                    <div class="node-box">
                        <span class="node-label">Комфорт</span>
                        <div id="nodeComfort" class="node-value">—</div>
                        <div id="titleComfort" class="node-title"></div>
                    </div>
                </div>

                <!-- Блок трактовки зоны комфорта -->
                <div id="comfortDescriptionBox" class="comfort-description-box">
                    <div class="comfort-description-header">
                        Зона комфорта души: <span id="descTitle"></span>
                    </div>
                    <div id="descText" class="comfort-description-text"></div>
                </div>
            </div>
        </div>
    </section>

    <!-- Блок вывода каталога услуг мастеров -->
    <h2 style="font-family: var(--font-heading); font-size: 24px; margin-bottom: 20px;">Доступные консультации</h2>

    <c:choose>
        <c:when test="${empty catalogItems}">
            <div class="alert-message">
                В каталоге пока нет активных услуг. Войдите под аккаунтом мастера и добавьте первую позицию.
            </div>
        </c:when>
        <c:otherwise>
            <div class="services-grid" style="display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 24px;">
                <c:forEach items="${catalogItems}" var="item">
                    <astro:serviceCard item="${item}" />
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <!-- JS-обработчик кнопки расчета -->
    <script>
        document.getElementById('calcBtn').addEventListener('click', function () {
            const birthDate = document.getElementById('birthDateInput').value;
            if (!birthDate) return;

            fetch('${pageContext.request.contextPath}/api/matrix/calculate?birthDate=' + encodeURIComponent(birthDate))
                .then(response => {
                    if (!response.ok) throw new Error('Ошибка сети');
                    return response.json();
                })
                .then(data => {
                    document.getElementById('nodePortrait').innerText = data.portraitArcana;
                    document.getElementById('nodeTalent').innerText = data.talentArcana;
                    document.getElementById('nodeMaterial').innerText = data.materialArcana;
                    document.getElementById('nodeComfort').innerText = data.comfortZoneArcana;

                    document.getElementById('titlePortrait').innerText = data.portraitTitle;
                    document.getElementById('titleTalent').innerText = data.talentTitle;
                    document.getElementById('titleMaterial').innerText = data.materialTitle;
                    document.getElementById('titleComfort').innerText = data.comfortZoneTitle;

                    const descBox = document.getElementById('comfortDescriptionBox');
                    document.getElementById('descTitle').innerText = data.comfortZoneTitle;
                    document.getElementById('descText').innerText = data.comfortZoneMeaning;
                    descBox.style.display = 'block';
                })
                .catch(err => console.error(err));
        });
    </script>
</astro:layout>