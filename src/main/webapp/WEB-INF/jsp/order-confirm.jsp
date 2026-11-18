<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Оформление заказа">
    <div class="form-shell form-shell-lg">
        <c:choose>
            <c:when test="${isSuccess}">
                <h1 class="page-title page-title-accent">Заявка принята</h1>
                <p class="success-text">
                    Ваш запрос и расчет узлов матрицы переданы мастеру. Разбор поступит после анализа карты.
                </p>
                <div class="text-center">
                    <a href="${pageContext.request.contextPath}/catalog" class="btn-primary btn-link-inline">
                        Вернуться в каталог
                    </a>
                </div>
            </c:when>

            <c:otherwise>
                <h1 class="page-title page-title-sm">Подтверждение услуги</h1>
                <p class="page-caption page-caption-compact">Передача натальных данных специалисту</p>

                <div class="order-summary-box">
                    <div class="order-summary-title"><c:out value="${serviceItem.title}"/></div>
                    <div class="order-summary-desc"><c:out value="${serviceItem.description}"/></div>
                    <div class="order-summary-price"><c:out value="${serviceItem.price}"/> ₽</div>
                </div>

                <c:if test="${param.error == 'empty_question'}">
                    <div class="alert-message">Пожалуйста, напишите суть вашего вопроса (поле не может состоять только из пробелов).</div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/order">
                    <input type="hidden" name="serviceId" value="${serviceItem.id}">

                    <div class="form-group">
                        <label for="question">Уточняющий запрос мастеру</label>
                        <textarea id="question" name="question" class="form-input" rows="3" placeholder="Укажите сферу вопроса (отношения, реализация, финансы)..." required></textarea>
                    </div>

                    <button type="submit" class="btn-block">Отправить заявку мастеру</button>
                </form>
            </c:otherwise>
        </c:choose>
    </div>
</astro:layout>