<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Управление услугами">
    <h1 class="page-title">Кабинет мастера: Управление услугами</h1>
    <p class="page-caption">Добавление, редактирование статуса, удаление консультаций и работа с заявками клиентов</p>
    <c:if test="${param.error == 'has_orders'}">
        <div class="alert-message">
            Нельзя удалить услугу, по которой уже есть оформленные заказы. Нажмите «В архив», чтобы скрыть её из каталога.
        </div>
    </c:if>

    <c:if test="${param.error == 'empty_fields'}">
        <div class="alert-message">
            Название и описание услуги не могут быть пустыми или состоять только из пробелов.
        </div>
    </c:if>

    <section class="calc-section section-block">
        <h2 class="section-heading">Новая услуга</h2>
        <form method="post" action="${pageContext.request.contextPath}/master/services">
            <div class="form-grid-3">
                <div class="form-group form-group-compact">
                    <label for="title">Название услуги</label>
                    <input type="text" id="title" name="title" class="form-input" placeholder="Например: Разбор кармического узла" required>
                </div>

                <div class="form-group form-group-compact">
                    <label for="price">Стоимость (₽)</label>
                    <input type="number" id="price" name="price" class="form-input" placeholder="3000" min="100" step="50" required>
                </div>

                <div class="form-group form-group-compact">
                    <label for="specializationId">Ключевой Аркан специализации</label>
                    <select id="specializationId" name="specializationId" class="form-input select-pointer">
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

            <button type="submit" class="btn-primary">Опубликовать услугу</button>
        </form>
    </section>

    <h2 class="section-heading">Реестр ваших позиций</h2>
    <c:choose>
        <c:when test="${empty masterServices}">
            <div class="alert-message section-block">У вас пока нет добавленных услуг. Заполните форму выше для публикации первого разбора.</div>
        </c:when>
        <c:otherwise>
            <table class="data-table section-block">
                <thead>
                <tr>
                    <th class="col-id">№</th>
                    <th>Название</th>
                    <th>Стоимость</th>
                    <th>Статус</th>
                    <th class="col-actions">Действия</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${masterServices}" var="srv" varStatus="loop">
                    <tr>
                        <td class="col-id"><c:out value="${loop.count}"/></td>
                        <td>
                            <div class="item-title"><c:out value="${srv.title}"/></div>
                            <div class="item-subtext"><c:out value="${srv.description}"/></div>
                        </td>
                        <td><c:out value="${srv.price}"/> ₽</td>
                        <td>
                            <span class="status-badge ${srv.active ? 'status-badge-active' : ''}">
                                    ${srv.active ? 'Активна' : 'В архиве'}
                            </span>
                        </td>
                        <td class="col-actions">
                            <div class="actions-row">
                                <form method="post" action="${pageContext.request.contextPath}/master/services" class="inline-form">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="serviceId" value="${srv.id}">
                                    <input type="hidden" name="status" value="${srv.active}">
                                    <button type="submit" class="btn-primary btn-sm">
                                            ${srv.active ? 'В архив' : 'Активировать'}
                                    </button>
                                </form>

                                <form method="post" action="${pageContext.request.contextPath}/master/services" class="inline-form" onsubmit="return confirm('Удалить позицию безвозвратно?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="serviceId" value="${srv.id}">
                                    <button type="submit" class="btn-primary btn-sm btn-danger">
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

    <h2 class="section-heading">Входящие заявки от клиентов</h2>
    <c:choose>
        <c:when test="${empty incomingOrders}">
            <div class="alert-message">Пока нет входящих заявок от клиентов.</div>
        </c:when>
        <c:otherwise>
            <table class="data-table">
                <thead>
                <tr>
                    <th class="col-id">№</th>
                    <th>Детали заказа</th>
                    <th>Вопрос клиента</th>
                    <th>Статус</th>
                    <th class="col-reply">Разбор мастера</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach items="${incomingOrders}" var="ord" varStatus="loop">
                    <tr>
                        <td class="col-id"><c:out value="${loop.count}"/></td>
                        <td>
                            <div class="item-title">Заявка #<c:out value="${loop.count}"/></div>
                            <div class="item-subtext">Стоимость: <c:out value="${ord.priceAtPurchase}"/> ₽</div>
                        </td>
                        <td class="item-title"><c:out value="${ord.clientQuestion}"/></td>
                        <td>
                            <span class="status-badge ${ord.status == 'COMPLETED' ? 'status-badge-active' : ''}">
                                <c:out value="${ord.status == 'COMPLETED' ? 'Выполнен' : 'Новая заявка'}"/>
                            </span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${ord.status == 'COMPLETED'}">
                                    <div class="item-subtext"><c:out value="${ord.masterResponse}"/></div>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${pageContext.request.contextPath}/master/services" class="reply-form">
                                        <input type="hidden" name="action" value="reply_order">
                                        <input type="hidden" name="orderId" value="${ord.id}">
                                        <input type="text" name="masterResponse" class="form-input input-compact" placeholder="Напишите трактовку..." required>
                                        <button type="submit" class="btn-primary btn-sm">Ответить</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</astro:layout>