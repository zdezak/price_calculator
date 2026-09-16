// script.js
(function () {
    // === DOM ===
    const modelSelect = document.getElementById('model');
    const colorSelect = document.getElementById('color');
    const glassSelect = document.getElementById('glass');
    const widthInput = document.getElementById('width');
    const heightInput = document.getElementById('height');
    const calcBtn = document.getElementById('calcBtn');
    const resultDiv = document.getElementById('result');

    const breakdownDiv = document.getElementById('breakdown');
    const bBasePrice = document.getElementById('bBasePrice');
    const bColorSurcharge = document.getElementById('bColorSurcharge');
    const bGlassSurcharge = document.getElementById('bGlassSurcharge');
    const bSizeSurcharge = document.getElementById('bSizeSurcharge');
    const bPercentSurcharge = document.getElementById('bPercentSurcharge');
    const bFinalPrice = document.getElementById('bFinalPrice');

    // === Хранилище данных с бэка ===
    let modelsData = [];

    // === Загрузка списков ===

    async function loadModels() {
        try {
            const response = await fetch('/models');
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const data = await response.json();
            modelsData = data;
            populateSelect(modelSelect, data, 'Выберите модель');
        } catch (error) {
            console.error('Ошибка загрузки моделей:', error);
            modelSelect.innerHTML = '<option value="">Ошибка загрузки</option>';
            modelSelect.disabled = true;
        }
    }

    async function loadColors() {
        try {
            const response = await fetch('/colors');
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const data = await response.json();
            populateSelect(colorSelect, data, 'Выберите цвет');
        } catch (error) {
            console.error('Ошибка загрузки цветов:', error);
            colorSelect.innerHTML = '<option value="">Ошибка загрузки</option>';
            colorSelect.disabled = true;
        }
    }

    async function loadGlasses(modelType) {
        if (!modelType) {
            glassSelect.innerHTML = '<option value="">Сначала выберите модель</option>';
            glassSelect.disabled = true;
            glassSelect.value = '';
            checkFormValidity();
            return;
        }

        glassSelect.innerHTML = '<option value="">Загрузка...</option>';
        glassSelect.disabled = true;

        try {
            const response = await fetch(`/glasses?modelType=${encodeURIComponent(modelType)}`);
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const data = await response.json();
            populateSelect(glassSelect, data, 'Выберите стекло');
            checkFormValidity();
        } catch (error) {
            console.error('Ошибка загрузки стёкол:', error);
            glassSelect.innerHTML = '<option value="">Ошибка загрузки</option>';
            glassSelect.disabled = true;
        }
    }

    function populateSelect(selectElement, data, placeholderText = 'Выберите...') {
        selectElement.innerHTML = '';

        const emptyOption = document.createElement('option');
        emptyOption.value = '';
        emptyOption.textContent = placeholderText;
        selectElement.appendChild(emptyOption);

        if (Array.isArray(data) && data.length > 0) {
            data.forEach(item => {
                const option = document.createElement('option');
                option.value = item.id;
                option.textContent = item.name;
                option.dataset.modelType = item.modelType ?? '';
                selectElement.appendChild(option);
            });
            selectElement.disabled = false;
        } else {
            const noOption = document.createElement('option');
            noOption.value = '';
            noOption.textContent = 'Нет доступных вариантов';
            selectElement.appendChild(noOption);
            selectElement.disabled = true;
        }
    }

    // === Валидация формы ===

    function checkFormValidity() {
        const modelSelected = modelSelect.value !== '';
        const colorSelected = colorSelect.value !== '';
        const glassSelected = glassSelect.value !== '';
        const widthVal = parseInt(widthInput.value);
        const heightVal = parseInt(heightInput.value);
        const widthValid = !isNaN(widthVal) && widthVal > 0;
        const heightValid = !isNaN(heightVal) && heightVal > 0;

        calcBtn.disabled = !(modelSelected && colorSelected && glassSelected && widthValid && heightValid);
    }

    // === Обработчик смены модели ===

    modelSelect.addEventListener('change', function () {
        const selectedOption = this.selectedOptions[0];
        const modelType = selectedOption?.dataset.modelType;
        loadGlasses(modelType || null);
    });

    colorSelect.addEventListener('change', checkFormValidity);
    glassSelect.addEventListener('change', checkFormValidity);
    widthInput.addEventListener('input', checkFormValidity);
    heightInput.addEventListener('input', checkFormValidity);

    // === Отображение разбивки цены ===

    function formatMoney(value) {
        // value приходит строкой или числом, приводим к числу с двумя знаками
        const num = Number(value);
        return num.toFixed(2) + ' ₽';
    }

    function showBreakdown(price) {
        bBasePrice.textContent = formatMoney(price.basePrice);
        bColorSurcharge.textContent = formatMoney(price.colorSurcharge);
        bGlassSurcharge.textContent = formatMoney(price.glassSurcharge);
        bSizeSurcharge.textContent = formatMoney(price.sizeSurcharge);
        bPercentSurcharge.textContent = price.percentSurcharge + ' %';
        bFinalPrice.textContent = formatMoney(price.finalPrice);
        breakdownDiv.classList.remove('hidden');
    }

    function hideBreakdown() {
        breakdownDiv.classList.add('hidden');
    }

    // === Обработчик кнопки "Рассчитать" ===

    calcBtn.addEventListener('click', async function () {
        const payload = {
            modelId: Number(modelSelect.value),
            colorId: Number(colorSelect.value),
            glassId: Number(glassSelect.value),
            width: parseInt(widthInput.value),
            height: parseInt(heightInput.value)
        };

        calcBtn.disabled = true;
        calcBtn.textContent = 'Расчёт...';
        resultDiv.textContent = '⏳ Выполняется расчёт...';
        resultDiv.className = '';

        try {
            const response = await fetch('/calculate', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            });

            if (!response.ok) {
                let errorText = `Ошибка ${response.status}`;
                try {
                    const errBody = await response.json();
                    if (errBody && errBody.error) errorText = errBody.error;
                } catch (e) { /* тело не JSON — оставляем стандартный текст */ }
                throw new Error(errorText);
            }

            const result = await response.json();
            resultDiv.textContent = `💰 Итого: ${formatMoney(result.finalPrice)}`;
            resultDiv.className = '';
            showBreakdown(result);
        } catch (error) {
            console.error('Ошибка расчёта:', error);
            hideBreakdown();
            resultDiv.textContent = `❌ Ошибка: ${error.message}`;
            resultDiv.className = 'error';
        } finally {
            calcBtn.textContent = 'Рассчитать стоимость';
            checkFormValidity();
        }
    });

    // === Инициализация ===

    async function init() {
        modelSelect.disabled = true;
        colorSelect.disabled = true;
        glassSelect.disabled = true;

        await Promise.all([loadModels(), loadColors()]);

        modelSelect.disabled = false;
        colorSelect.disabled = false;

        glassSelect.innerHTML = '<option value="">Выберите модель сначала</option>';
        glassSelect.disabled = true;

        checkFormValidity();
    }

    init();
})();