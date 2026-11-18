<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Регистрация">
    <div class="form-shell form-shell-md">
        <h1 class="page-title page-title-center">Регистрация</h1>

        <c:if test="${not empty errorMessage}">
            <div class="alert-message"><c:out value="${errorMessage}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/auth">
            <input type="hidden" name="action" value="register">

            <div class="form-group">
                <label for="name">Имя или псевдоним</label>
                <input type="text" id="name" name="name" class="form-input" required>
            </div>

            <div class="form-group">
                <label for="email">Электронная почта</label>
                <input type="email" id="email" name="email" class="form-input" required>
            </div>

            <div class="form-group">
                <label for="password">Пароль</label>
                <input type="password" id="password" name="password" class="form-input" required minlength="4">
            </div>

            <div class="form-group">
                <label for="birthDate">Дата рождения (для натальной карты)</label>
                <input type="date" id="birthDate" name="birthDate" class="form-input" required>
            </div>

            <div class="form-group">
                <label for="role">Роль в платформе</label>
                <select id="role" name="role" class="form-input select-pointer">
                    <option value="CLIENT">Клиент (поиск специалистов и разборов)</option>
                    <option value="MASTER">Мастер (размещение услуг)</option>
                </select>
            </div>

            <div class="form-group">
                <label for="bio">О себе / Специализация</label>
                <textarea id="bio" name="bio" class="form-input textarea-vertical" rows="3"></textarea>
            </div>

            <button type="submit" class="btn-block btn-submit-spaced">Создать профиль</button>
        </form>

        <div class="auth-switch">
            Уже зарегистрированы? <a href="${pageContext.request.contextPath}/auth?action=login" class="auth-switch-link">Войти</a>
        </div>
    </div>
</astro:layout>