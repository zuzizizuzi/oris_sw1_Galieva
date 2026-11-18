<%@ tag description="Карточка услуги" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="item" required="true" type="ru.itis.astro.dto.MasterMatchDto" %>

<article class="service-card">
    <div>
        <div class="card-header">
            <h2 class="card-title"><c:out value="${item.service.title}"/></h2>
            <div class="card-match">Совместимость: <c:out value="${item.matchPercentage}"/>%</div>
        </div>

        <div class="card-body">
            <p class="card-description"><c:out value="${item.service.description}"/></p>
        </div>
    </div>

    <div class="card-footer">
        <div class="card-meta">
            <span class="meta-author">Специалист: <c:out value="${item.master != null ? item.master.name : 'Не указан'}"/></span>
            <span class="meta-price"><c:out value="${item.service.price}"/> руб.</span>
        </div>

        <form method="get" action="${pageContext.request.contextPath}/order">
            <input type="hidden" name="serviceId" value="${item.service.id}">
            <button type="submit" class="btn-primary">Выбрать</button>
        </form>
    </div>
</article>