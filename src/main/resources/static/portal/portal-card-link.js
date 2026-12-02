(function () {
    function isInteractive(target) {
        return !!target.closest('a,button,input,select,textarea,label,[role="button"]');
    }

    function openProfilePanel(card) {
        var toggle = document.getElementById('profileToggle');
        var panel = document.getElementById('profilePanel');
        if (!toggle || !panel || card.getAttribute('data-open-profile-card') !== 'true') {
            return false;
        }
        panel.hidden = false;
        toggle.setAttribute('aria-expanded', 'true');
        toggle.focus();
        return true;
    }

    function followCard(card) {
        var href = card.getAttribute('data-card-href');
        if (href) {
            window.location.href = href;
            return;
        }
        openProfilePanel(card);
    }

    document.querySelectorAll('[data-card-href],[data-open-profile-card]').forEach(function (card) {
        card.addEventListener('click', function (event) {
            if (isInteractive(event.target)) return;
            followCard(card);
        });
        card.addEventListener('keydown', function (event) {
            if (event.key !== 'Enter' && event.key !== ' ') return;
            if (isInteractive(event.target)) return;
            event.preventDefault();
            followCard(card);
        });
    });
})();
