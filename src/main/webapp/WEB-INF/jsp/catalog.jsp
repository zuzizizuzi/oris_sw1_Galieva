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

    <!-- Реальный рабочий инструмент: расчет матрицы на лету без перезагрузки -->
    <section class="calc-section">
        <div class="calc-row">
            <div>
                <div class="form-group">
                    <label for="birthDate">Дата рождения для калибровки</label>
                    <input type="date" id="birthDate" class="form-input" value="2000-01-01">
                </div>
                <button type="button" id="calcBtn" class="btn-block">Рассчитать узлы</button>
            </div>

            <div class="matrix-results" id="matrixResultContainer">
                <div class="matrix-item">
                    <div class="matrix-label">Портрет</div>
                    <div class="matrix-val" id="resPortrait">--</div>
                </div>
                <div class="matrix-item">
                    <div class="matrix-label">Таланты</div>
                    <div class="matrix-val" id="resTalent">--</div>
                </div>
                <div class="matrix-item">
                    <div class="matrix-label">Материя</div>
                    <div class="matrix-val" id="resMaterial">--</div>
                </div>
                <div class="matrix-item">
                    <div class="matrix-label">Комфорт</div>
                    <div class="matrix-val" id="resComfort">--</div>
                </div>
            </div>
        </div>
    </section>

    <!-- Сетка карточек -->
    <div class="catalog-grid">
        <c:forEach items="${catalogItems}" var="entry">
            <astro:serviceCard item="${entry}" />
        </c:forEach>
    </div>

    <!-- AJAX-скрипт со скелетон-лоадером -->
    <script>
        document.getElementById('calcBtn').addEventListener('click', function() {
            const dateInput = document.getElementById('birthDate').value;
            if (!dateInput) return;

            const fields = ['resPortrait', 'resTalent', 'resMaterial', 'resComfort'];
            fields.forEach(id => {
                const el = document.getElementById(id);
                el.innerText = '';
                el.classList.add('skeleton-box');
                el.style.height = '32px';
            });

            fetch('${pageContext.request.contextPath}/api/matrix/calculate?birthDate=' + dateInput)
                .then(response => {
                    if (!response.ok) throw new Error('Ошибка расчета');
                    return response.json();
                })
                .then(data => {
                    fields.forEach(id => document.getElementById(id).classList.remove('skeleton-box'));
                    document.getElementById('resPortrait').innerText = data.portraitArcana;
                    document.getElementById('resTalent').innerText = data.talentArcana;
                    document.getElementById('resMaterial').innerText = data.materialArcana;
                    document.getElementById('resComfort').innerText = data.comfortZoneArcana;
                })
                .catch(() => {
                    fields.forEach(id => {
                        const el = document.getElementById(id);
                        el.classList.remove('skeleton-box');
                        el.innerText = '0';
                    });
                });
        });
    </script>
</astro:layout>
