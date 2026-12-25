(() => {
    const key = 'dmboats-analytics-v1';
    const settings = document.querySelectorAll('[data-cookie-settings]');
    let choice = null;
    try {
        choice = localStorage.getItem(key);
    } catch {
        // Analytics stays off when a preference cannot be loaded.
    }

    function startAnalytics() {
        if (!document.body.hasAttribute('data-metrika') || window.ym) return;

        window.ym = function (...args) {
            (window.ym.a ||= []).push(args);
        };
        window.ym.l = Date.now();
        window.ym(103118019, 'init', { clickmap: true, trackLinks: true, accurateTrackBounce: true });

        const script = document.createElement('script');
        script.async = true;
        script.src = 'https://mc.yandex.ru/metrika/tag.js';
        document.head.append(script);
    }

    document.body.insertAdjacentHTML('beforeend', `
        <section class="cookie-notice" aria-label="Настройки cookies" hidden>
            <p>Разрешить Яндекс Метрике собирать статистику посещений? Отказ не влияет на работу сайта и отправку заявок. <a href="/privacy.html#cookies">Подробнее о cookies</a>.</p>
            <button type="button" data-analytics-choice="deny">Отклонить аналитику</button>
            <button type="button" data-analytics-choice="allow">Разрешить аналитику</button>
        </section>`);
    const notice = document.querySelector('.cookie-notice');
    let opener;
    let analyticsAllowed = choice === 'allow';

    for (const button of settings) {
        button.addEventListener('click', () => {
            opener = button;
            notice.hidden = false;
            notice.querySelector('button').focus();
        });
    }

    notice.addEventListener('click', (event) => {
        const button = event.target.closest('[data-analytics-choice]');
        if (!button) return;

        const nextChoice = button.dataset.analyticsChoice;
        const revoke = analyticsAllowed && nextChoice === 'deny';
        try {
            localStorage.setItem(key, nextChoice);
        } catch {
            if (nextChoice === 'allow') return;
        }
        notice.hidden = true;
        opener?.focus();
        analyticsAllowed = nextChoice === 'allow';
        if (revoke) location.reload();
        if (analyticsAllowed) startAnalytics();
    });

    if (analyticsAllowed) startAnalytics();
    if (choice !== 'allow' && choice !== 'deny' && document.body.hasAttribute('data-metrika')) {
        notice.hidden = false;
    }
})();
