<%--
  Created by IntelliJ IDEA.
  User: Surface
  Date: 09.11.2026
  Time: 21:23
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Управление услугами">
    <h1 class="page-title">Кабинет мастера: Управление услугами</h1>
    <p class="page-caption">Добавление, редактирование статуса и удаление астрологических консультаций</p>

    <!-- Секция CREATE: Форма добавления новой услуги -->
    <section class="calc-section" style="margin-bottom: 32px;">
        <h2 style="font-family: var(--font-heading); font-size: 24px; margin-bottom: 20px;">Новая услуга</h2>
        <form method="post" action="${pageContext.request.contextPath}/master/services">
            <div style="display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 20px; margin-bottom: 16px;">
                <div class="form-group" style="margin-bottom: 0;">
                    <label for="title">Название услуги</label>
                    <input type="text" id="title" name="title" class="form-input" placeholder="Например: Разбор кармического узла" required>
                </div>
                <div class="form-group" style="margin-bottom: 0;">
                    <label for="price">Стоимость (₽)</label>
                    <input type="number" id="price" name="price" class="form-input" placeholder="3000" min="100" step="50" required>
                </div>
                <div class="form-group" style="margin-bottom: 0;">
                    <label for="specializationId">Ключевой Аркан специализации</label>
                    <select id="specializationId" name="specializationId" class="form-input" style="cursor: pointer;">
                        <option value="1">1. Маг (Лидерство и созидание)</option>
                        <option value="2">2. Верховная Жрица (Интуиция и тайна)</option>
                        <option value="3">3. Императрица (Изобилие и семья)</option>
                        <option value="4">4. Император (Власть и бизнес)</option>
                        <option value="5">5. Иерофант (Обучение и закон)</option>
                        <option value="6">6. Влюбленные (Отношения и любовь)</option>
                        <option value="7">7. Колесница (Движение и победа)</option>
                        <option value="8">8. Справедливость (Кармический баланс)</option>
                        <option value="9">9. Отшельник (Мудрость и глубина)</option>
                        <option value="10">10. Колесо Фортуны (Удача и денежный поток)</option>
                        <option value="11">11. Сила (Энергия и страсть)</option>
                        <option value="12">12. Повешенный (Психология и новый взгляд)</option>
                        <option value="13">13. Трансформация (Перерождение и перемены)</option>
                        <option value="14">14. Умеренность (Гармония и исцеление)</option>
                        <option value="15">15. Дьявол (Большие деньги и влияние)</option>
                        <option value="16">16. Башня (Освобождение и прорыв)</option>
                        <option value="17">17. Звезда (Таланты и сцена)</option>
                        <option value="18">18. Луна (Подсознание и эзотерика)</option>
                        <option value="19">19. Солнце (Процветание и успех)</option>
                        <option value="20">20. Страшный Суд (Родовая карма и призвание)</option>
                        <option value="21">21. Мир (Глобализация и свобода)</option>
                        <option value="22">22. Шут (Обнуление и легкий старт)</option>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label for="description">Описание методики разбора</label>
                <textarea id="description" name="description" class="form-input" rows="2" placeholder="Краткое описание консультации" required></textarea>
            </div>

            <button type="submit" class="btn-primary" style="padding: 12px 24px;">Опубликовать услугу</button>
        </form>
    </section>

    <!-- Секция READ, UPDATE, DELETE: Таблица текущих услуг мастера -->
    <h2 style="font-family: var(--font-heading); font-size: 24px; margin-bottom: 16px;">Реестр ваших позиций</h2>
    <c:choose>
        <c:when test="${empty masterServices}">
            <div class="alert-message">У вас пока нет добавленных услуг. Заполните форму выше для публикации первого разбора.</div>
        </c:when>
        <c:otherwise>
            <table class="data-table">
                <thead>
                <tr>
                    <th style="width: 50px;">ID</th>
                    <th>Название</th>
                    <th>Стоимость</th>
                    <th>Статус</th>
                    <th style="text-align: right;">Действия</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${masterServices}" var="srv">
                    <tr>
                        <td style="color: var(--text-muted);">${srv.id}</td>
                        <td>
                            <strong style="color: var(--text-primary);">${srv.title}</strong>
                            <div style="font-size: 12px; color: var(--text-secondary); margin-top: 4px;">${srv.description}</div>
                        </td>
                        <td>${srv.price} ₽</td>
                        <td>
                                <span style="font-size: 12px; padding: 2px 6px; border: 1px solid var(--border-color); ${srv.active ? 'color: var(--accent);' : 'color: var(--text-muted);'}">
                                        ${srv.active ? 'Активна' : 'В архиве'}
                                </span>
                        </td>
                        <td style="text-align: right;">
                            <div style="display: inline-flex; gap: 8px;">
                                <!-- Переключение активности (UPDATE) -->
                                <form method="post" action="${pageContext.request.contextPath}/master/services" style="margin: 0;">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="serviceId" value="${srv.id}">
                                    <input type="hidden" name="status" value="${srv.active}">
                                    <button type="submit" class="btn-primary" style="padding: 6px 12px; font-size: 11px;">
                                            ${srv.active ? 'В архив' : 'Активировать'}
                                    </button>
                                </form>

                                <!-- Удаление (DELETE) -->
                                <form method="post" action="${pageContext.request.contextPath}/master/services" style="margin: 0;" onsubmit="return confirm('Удалить позицию безвозвратно?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="serviceId" value="${srv.id}">
                                    <button type="submit" class="btn-primary" style="padding: 6px 12px; font-size: 11px; border-color: #8b3a3a; color: #d67a7a;">
                                        Удалить
                                    </button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</astro:layout>