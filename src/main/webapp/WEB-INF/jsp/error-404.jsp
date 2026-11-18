<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" language="java" %>
<%@ taglib prefix="astro" tagdir="/WEB-INF/tags" %>

<astro:layout title="Страница не найдена">
    <div class="form-shell form-shell-lg text-center">
        <div class="error-code-404">404</div>
        <h1 class="page-title page-title-sm">Узел не обнаружен</h1>
        <p class="success-text">
            Похоже, звёзды не проложили маршрут по этому адресу или страница была перемещена.
        </p>
        <a href="${pageContext.request.contextPath}/catalog" class="btn-primary btn-link-inline">
            Вернуться в каталог
        </a>
    </div>
</astro:layout>