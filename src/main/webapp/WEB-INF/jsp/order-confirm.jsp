<%--
  Created by IntelliJ IDEA.
  User: Surface
  Date: 10.11.2026
  Time: 14:50
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Оформление заказа">
    <div class="form-shell" style="max-width: 560px;">
        <c:choose>
            <c:when test="${isSuccess}">
                <h1 class="page-title" style="font-size: 26px; text-align: center; color: var(--accent); margin-bottom: 16px;">
                    Заявка принята
                </h1>
                <p style="text-align: center; color: var(--text-secondary); margin-bottom: 28px; font-size: 14px; line-height: 1.6;">
                    Ваш запрос и расчет узлов матрицы переданы мастеру. Разбор поступит после анализа карты.
                </p>
                <div style="text-align: center;">
                    <a href="${pageContext.request.contextPath}/catalog" class="btn-primary" style="text-decoration: none; display: inline-block;">
                        Вернуться в каталог
                    </a>
                </div>
            </c:when>

            <c:otherwise>
                <h1 class="page-title" style="font-size: 26px; margin-bottom: 8px;">Подтверждение услуги</h1>
                <p class="page-caption" style="margin-bottom: 24px;">Передача натальных данных специалисту</p>

                <div style="border: 1px solid var(--border-color); background-color: var(--bg-main); padding: 20px; margin-bottom: 24px;">
                    <div style="font-family: var(--font-heading); font-size: 22px; color: var(--text-primary); margin-bottom: 6px;">
                            ${serviceItem.title}
                    </div>
                    <div style="font-size: 13px; color: var(--text-secondary); margin-bottom: 14px; line-height: 1.5;">
                            ${serviceItem.description}
                    </div>
                    <div style="font-size: 18px; font-weight: 600; color: var(--accent);">
                            ${serviceItem.price} ₽
                    </div>
                </div>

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