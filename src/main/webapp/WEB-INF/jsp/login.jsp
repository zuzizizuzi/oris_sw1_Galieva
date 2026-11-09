<%--
  Created by IntelliJ IDEA.
  User: Surface
  Date: 09.11.2026
  Time: 20:38
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Вход в кабинет">
    <div class="form-shell">
        <h1 class="page-title" style="font-size: 28px; text-align: center; margin-bottom: 24px;">Вход в систему</h1>

        <c:if test="${not empty errorMessage}">
            <div class="alert-message">${errorMessage}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/auth">
            <input type="hidden" name="action" value="login">

            <div class="form-group">
                <label for="email">Электронная почта</label>
                <input type="email" id="email" name="email" class="form-input" required autofocus>
            </div>

            <div class="form-group">
                <label for="password">Пароль</label>
                <input type="password" id="password" name="password" class="form-input" required>
            </div>

            <button type="submit" class="btn-block" style="margin-top: 12px;">Войти</button>
        </form>

        <div style="margin-top: 24px; text-align: center; font-size: 13px; color: var(--text-muted);">
            Нет аккаунта? <a href="${pageContext.request.contextPath}/auth?action=register" style="color: var(--accent); text-decoration: none;">Зарегистрироваться</a>
        </div>
    </div>
</astro:layout>
