<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Вход в кабинет">
    <div class="form-shell">
        <h1 class="page-title page-title-center">Вход в систему</h1>

        <c:if test="${not empty errorMessage}">
            <div class="alert-message"><c:out value="${errorMessage}"/></div>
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

            <button type="submit" class="btn-block btn-submit-spaced">Войти</button>
        </form>

        <div class="auth-switch">
            Нет аккаунта? <a href="${pageContext.request.contextPath}/auth?action=register" class="auth-switch-link">Зарегистрироваться</a>
        </div>
    </div>
</astro:layout>