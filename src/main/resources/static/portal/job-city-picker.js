(function () {
    var modal = document.querySelector('[data-city-modal]');
    if (!modal) return;

    var openButtons = document.querySelectorAll('[data-city-open]');
    var closeButton = modal.querySelector('[data-city-close]');
    var searchInput = modal.querySelector('#citySearchInput');
    var cityButtons = modal.querySelectorAll('[data-city-value]');
    var provinceItems = modal.querySelectorAll('.city-province-list article');
    var empty = modal.querySelector('.city-picker-empty');
    var lastFocused = null;

    function openModal() {
        lastFocused = document.activeElement;
        modal.hidden = false;
        document.body.classList.add('city-picker-open');
        if (searchInput) {
            searchInput.value = '';
            filterCities('');
            searchInput.focus();
        }
    }

    function closeModal() {
        modal.hidden = true;
        document.body.classList.remove('city-picker-open');
        if (lastFocused && typeof lastFocused.focus === 'function') {
            lastFocused.focus();
        }
    }

    function normalizeCity(value) {
        return (value || '').trim();
    }

    function chooseCity(value) {
        var city = normalizeCity(value);
        var params = new URLSearchParams(window.location.search);
        if (!city || city === '全国') {
            params.delete('city');
        } else {
            params.set('city', city);
        }
        params.set('page', '1');
        var query = params.toString();
        var targetPath = window.location.pathname === '/jobs' ? window.location.pathname : '/jobs';
        window.location.href = targetPath + (query ? '?' + query : '');
    }

    function filterCities(keyword) {
        var value = normalizeCity(keyword).toLowerCase();
        var visibleCount = 0;
        cityButtons.forEach(function (button) {
            var matched = !value || button.textContent.trim().toLowerCase().indexOf(value) !== -1;
            button.hidden = !matched;
            if (matched) visibleCount++;
        });
        provinceItems.forEach(function (item) {
            var hasVisibleCity = Array.prototype.some.call(item.querySelectorAll('[data-city-value]'), function (button) {
                return !button.hidden;
            });
            item.hidden = !hasVisibleCity;
        });
        if (empty) empty.hidden = visibleCount !== 0;
    }

    openButtons.forEach(function (button) {
        button.addEventListener('click', function (event) {
            event.preventDefault();
            openModal();
        });
    });

    if (closeButton) {
        closeButton.addEventListener('click', closeModal);
    }

    modal.addEventListener('click', function (event) {
        if (event.target === modal) closeModal();
    });

    cityButtons.forEach(function (button) {
        button.addEventListener('click', function () {
            chooseCity(button.getAttribute('data-city-value'));
        });
    });

    if (searchInput) {
        searchInput.addEventListener('input', function () {
            filterCities(searchInput.value);
        });
    }

    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && !modal.hidden) {
            closeModal();
        }
    });
})();
