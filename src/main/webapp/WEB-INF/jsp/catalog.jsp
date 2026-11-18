<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Каталог услуг">
    <h1 class="page-title">Реестр астрологических услуг</h1>
    <p class="page-caption">Ранжирование специалистов на базе персонального астрологического резонанса</p>

    <section class="calc-section calc-section-spaced">
        <div class="calc-wrapper">
            <div>
                <div class="form-group">
                    <label for="birthDateInput">Дата рождения для калибровки</label>
                    <input type="date" id="birthDateInput" class="form-input" value="2000-01-01">
                </div>
                <button type="button" id="calcBtn" class="btn-primary btn-calc" data-context-path="${pageContext.request.contextPath}">
                    Рассчитать узлы
                </button>
            </div>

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

                <div id="comfortDescriptionBox" class="comfort-description-box">
                    <div class="comfort-description-header">
                        Зона комфорта души (ваш основной аркан): <span id="descTitle"></span>
                    </div>
                    <div id="descText" class="comfort-description-text"></div>
                </div>
            </div>
        </div>
    </section>

    <h2 class="section-heading">Доступные консультации</h2>

    <c:choose>
        <c:when test="${empty catalogItems}">
            <div class="alert-message">
                В каталоге пока нет активных услуг. Войдите под аккаунтом мастера и добавьте первую позицию.
            </div>
        </c:when>
        <c:otherwise>
            <div class="services-grid">
                <c:forEach items="${catalogItems}" var="item">
                    <astro:serviceCard item="${item}" />
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <script src="${pageContext.request.contextPath}/static/js/matrix-calc.js?v=1"></script>
</astro:layout>