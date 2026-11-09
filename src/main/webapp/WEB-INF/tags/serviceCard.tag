<%@ tag description="Карточка услуги" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="item" required="true" type="ru.itis.astro.dto.MasterMatchDto" %>

<article class="service-card">
    <div>
        <div class="card-header">
            <h2 class="card-title">${item.service.title}</h2>
            <div class="card-match">Совместимость: ${item.matchPercentage}%</div>
        </div>

        <div class="card-body">
            <p class="card-description">${item.service.description}</p>
        </div>
    </div>

    <div class="card-footer">
        <div class="card-meta">
            <span class="meta-author">Специалист: ${item.master != null ? item.master.name : 'Не указан'}</span>
            <span class="meta-price">${item.service.price} руб.</span>
        </div>

        <form method="get" action="${pageContext.request.contextPath}/order">
            <input type="hidden" name="serviceId" value="${item.service.id}">
            <button type="submit" class="btn-primary">Выбрать</button>
        </form>
    </div>
</article>