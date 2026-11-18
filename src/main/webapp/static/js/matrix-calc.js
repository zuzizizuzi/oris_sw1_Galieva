document.addEventListener('DOMContentLoaded', () => {
    const calcBtn = document.getElementById('calcBtn');
    if (!calcBtn) return;

    const contextPath = calcBtn.dataset.contextPath || '';

    calcBtn.addEventListener('click', async () => {
        const birthDate = document.getElementById('birthDateInput').value;
        if (!birthDate) return;

        try {
            const url = `${contextPath}/api/matrix/calculate?birthDate=${encodeURIComponent(birthDate)}`;
            const response = await fetch(url);

            if (!response.ok) {
                throw new Error('Ошибка ответа сервера: ' + response.status);
            }

            const data = await response.json();

            document.getElementById('nodePortrait').innerText = data.portraitArcana;
            document.getElementById('nodeTalent').innerText = data.talentArcana;
            document.getElementById('nodeMaterial').innerText = data.materialArcana;
            document.getElementById('nodeComfort').innerText = data.comfortZoneArcana;

            document.getElementById('titlePortrait').innerText = data.portraitTitle;
            document.getElementById('titleTalent').innerText = data.talentTitle;
            document.getElementById('titleMaterial').innerText = data.materialTitle;
            document.getElementById('titleComfort').innerText = data.comfortZoneTitle;

            const descBox = document.getElementById('comfortDescriptionBox');
            document.getElementById('descTitle').innerText = data.comfortZoneTitle;
            document.getElementById('descText').innerText = data.comfortZoneMeaning;
            descBox.style.display = 'block';
        } catch (err) {
            console.error('Ошибка расчёта матрицы:', err);
        }
    });
});