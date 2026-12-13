(function () {
    var KEY = 'docutrack-theme';

    function saved() {
        try { return localStorage.getItem(KEY); } catch (e) { return null; }
    }

    function preferred() {
        var s = saved();
        if (s === 'light' || s === 'dark') return s;
        return window.matchMedia && window.matchMedia('(prefers-color-scheme: dark)').matches
            ? 'dark' : 'light';
    }

    function apply(theme) {
        document.documentElement.setAttribute('data-bs-theme', theme);
        var buttons = document.querySelectorAll('[data-theme-toggle]');
        for (var i = 0; i < buttons.length; i++) {
            buttons[i].textContent = theme === 'dark' ? '\u2600 Light mode' : '\uD83C\uDF19 Dark mode';
        }
    }

    // Runs while the page is loading, so there is no light-to-dark flash
    apply(preferred());

    document.addEventListener('DOMContentLoaded', function () {
        apply(preferred());
        var buttons = document.querySelectorAll('[data-theme-toggle]');
        for (var i = 0; i < buttons.length; i++) {
            buttons[i].addEventListener('click', function () {
                var next = document.documentElement.getAttribute('data-bs-theme') === 'dark' ? 'light' : 'dark';
                try { localStorage.setItem(KEY, next); } catch (e) {}
                apply(next);
            });
        }
    });
})();