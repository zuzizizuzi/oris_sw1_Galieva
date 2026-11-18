<%@ tag description="Минималистичный макет Астромаркета" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>

<!DOCTYPE html>
<html lang="ru">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${title}"/> | Астромаркет</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/style.css?v=2">
</head>
<body>
<header class="site-header">
    <div class="header-container">
        <a href="${pageContext.request.contextPath}/catalog" class="logo">Астромаркет</a>

        <nav class="main-nav">
            <a href="${pageContext.request.contextPath}/catalog">Каталог</a>

            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <c:if test="${sessionScope.currentUser.role == 'MASTER'}">
                        <a href="${pageContext.request.contextPath}/master/services" class="nav-link-active">Услуги и заявки</a>
                    </c:if>
                    <div class="auth-block">
                        <span class="user-label">Кабинет: <span class="user-name"><c:out value="${sessionScope.currentUser.name}"/></span></span>
                        <a href="${pageContext.request.contextPath}/auth?action=logout">Выйти</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="auth-block">
                        <a href="${pageContext.request.contextPath}/auth?action=login">Вход</a>
                        <a href="${pageContext.request.contextPath}/auth?action=register">Регистрация</a>
                    </div>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main class="page-content">
    <jsp:doBody/>
</main>

<footer class="site-footer">
    <div class="footer-container">
        <span>(c) Астромаркет. Ваши права защищены, звезды за вас постоят.</span>
        <div class="footer-nav">
            <a href="${pageContext.request.contextPath}/terms">Пользовательское соглашение</a>
            <a href="${pageContext.request.contextPath}/privacy">Политика конфиденциальности</a>
        </div>
    </div>
</footer>
</body>
</html>