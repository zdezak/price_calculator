// script.js
(function () {
    // DOM-элементы
    const modelSelect = document.getElementById('model');
    const colorSelect = document.getElementById('color');
    const glassSelect = document.getElementById('glass');
    const widthInput = document.getElementById('width');
    const heightInput = document.getElementById('height');
    const calcBtn = document.getElementById('calcBtn');
    const resultDiv = document.getElementById('result');

    // Хранилище для соответствия id -> name (понадобится, если будем передавать id)
    // Пока используем только name, но id сохраняем для возможного расширения.
    let modelsData = [];
    let colorsData = [];
    let glassesData = [];

    // Функция загрузки списка моделей (GET /models)
    async function loadModels() {
        try {
            const response = await fetch('/models');
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const data = await response.json();
            modelsData = data;
            populateSelect(modelSelect, data, 'Выберите модель');
            // После загрузки моделей, если есть выбранная, загружаем стёкла для неё
            // Но лучше привязать к событию change, а пока просто установим первую модель как выбранную?
            // Оставим пустым, пользователь сам выберет.
            // Однако, чтобы стёкла загрузились, нужно вызвать loadGlasses при выборе.
            // Установим слушатель change.
        } catch (error) {
            console.error('Ошибка загрузки моделей:', error);
            modelSelect.innerHTML = '<option value="">Ошибка загрузки</option>';
            modelSelect.disabled = true;
        }
    }

    // Функция загрузки цветов (GET /colors)
    async function loadColors() {
        try {
            const response = await fetch('/colors');
            if (!response.ok) throw new Error(`HTTP ${response.status}`);
            const data = await response.json();
            colorsData = data;
            populateSelect(colorSelect, data, 'Выберите цвет');
        } catch (error) {
            console.error('Ошибка загрузки цветов:', error);
            colorSelect.innerHTML = '<option value="">Ошибка загрузки</option>';
            colorSelect.disabled = true;
        }
    }

    // Функция загрузки стёкол (POST /glasses) с передачей ModelType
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
            glassesData = data;
            populateSelect(glassSelect, data, 'Выберите стекло');
            checkFormValidity();
        } catch (error) {
            console.error('Ошибка загрузки стёкол:', error);
            glassSelect.innerHTML = '<option value="">Ошибка загрузки</option>';
            glassSelect.disabled = true;
        }
    }

    // Универсальная функция заполнения select из массива объектов {id, name, ...}
    function populateSelect(selectElement, data, placeholderText = 'Выберите...') {
        selectElement.innerHTML = '';
        const emptyOption = document.createElement('option');
        emptyOption.value = '';
        emptyOption.textContent = placeholderText;
        selectElement.appendChild(emptyOption);

        if (Array.isArray(data) && data.length > 0) {
            data.forEach(item => {
                const option = document.createElement('option');
                // Используем name как value (так как в DTO расчёта используются названия)
                option.value = item.name;
                option.textContent = item.name;
                // Можно сохранить id в data-атрибуте для будущего использования
                option.dataset.id = item.id;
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

    // Проверка заполненности формы
    function checkFormValidity() {
        const modelSelected = modelSelect.value && modelSelect.value !== '';
        const colorSelected = colorSelect.value && colorSelect.value !== '';
        const glassSelected = glassSelect.value && glassSelect.value !== '';
        const widthVal = parseInt(widthInput.value);
        const heightVal = parseInt(heightInput.value);
        const widthValid = !isNaN(widthVal) && widthVal > 0;
        const heightValid = !isNaN(heightVal) && heightVal > 0;

        const allFilled = modelSelected && colorSelected && glassSelected && widthValid && heightValid;
        calcBtn.disabled = !allFilled;
        return allFilled;
    }

    // Обработчик изменения модели – перезагружаем стёкла
    modelSelect.addEventListener('change', function () {
        const selectedOption = this.options[this.selectedIndex];
        // Получаем ModelType из data-атрибута? Но у нас в DTO есть modelType, но мы не сохранили его в option.
        // Мы можем либо добавить его в data-атрибут при заполнении, либо найти в modelsData по имени.
        // Проще: найти в modelsData по выбранному name.
        const selectedName = this.value;
        if (selectedName) {
            const model = modelsData.find(m => m.name === selectedName);
            if (model) {
                loadGlasses(model.modelType);
                return;
            }
        }
        // Если не нашли или выбрана пустая строка
        loadGlasses(null);
    });

    // Остальные обработчики изменений
    colorSelect.addEventListener('change', checkFormValidity);
    glassSelect.addEventListener('change', checkFormValidity);
    widthInput.addEventListener('input', checkFormValidity);
    heightInput.addEventListener('input', checkFormValidity);

    // Обработчик кнопки "Рассчитать"
    calcBtn.addEventListener('click', async function () {
        // Берём ID из data-атрибута выбранных опций
        const modelOption = modelSelect.selectedOptions[0];
        const colorOption = colorSelect.selectedOptions[0];
        const glassOption = glassSelect.selectedOptions[0];

        const payload = {
            modelId: Number(modelOption.dataset.id),
            colorId: Number(colorOption.dataset.id),
            glassId: Number(glassOption.dataset.id),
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
                    const errBody = await response.text();
                    if (errBody) errorText += `: ${errBody}`;
                } catch (e) { }
                throw new Error(errorText);
            }

            const result = await response.json();
            resultDiv.textContent = `💰 Итого: ${result.finalPrice} ₽`;
            resultDiv.className = '';
        } catch (error) {
            console.error('Ошибка расчёта:', error);
            resultDiv.textContent = `❌ Ошибка: ${error.message}`;
            resultDiv.className = 'error';
        } finally {
            calcBtn.textContent = 'Рассчитать стоимость';
            checkFormValidity();
        }
    });

    // Инициализация: загружаем модели и цвета параллельно
    async function init() {
        // Блокируем все select на время загрузки
        modelSelect.disabled = true;
        colorSelect.disabled = true;
        glassSelect.disabled = true;

        await Promise.all([loadModels(), loadColors()]);

        // После загрузки моделей и цветов разблокируем их
        modelSelect.disabled = false;
        colorSelect.disabled = false;

        // Если есть первая модель – можно автоматически загрузить стёкла для неё?
        // Но лучше оставить пользователю выбор, поэтому не загружаем автоматически.
        // Однако select стёкол всё ещё заблокирован. Разблокируется при выборе модели.
        // Показываем подсказку в стекле
        glassSelect.innerHTML = '<option value="">Выберите модель сначала</option>';
        glassSelect.disabled = true;

        // Проверяем валидность (все поля пустые – кнопка неактивна)
        checkFormValidity();
    }

    // Запускаем
    init();
})();