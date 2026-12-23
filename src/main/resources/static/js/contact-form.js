const requestForm = document.getElementById('requestForm');
const submitRequestButton = document.getElementById('submitRequestButton');

requestForm.addEventListener('submit', async (event) => {
    event.preventDefault();
    if (submitRequestButton.disabled) return;

    const fields = Object.fromEntries(new FormData(requestForm));
    for (const field of Object.keys(fields)) {
        fields[field] = fields[field].trim();
    }

    if (!fields.name || (!fields.phone && !fields.email)) {
        alert('Укажите имя и оставьте телефон или email.');
        return;
    }

    const { model, motor, ...application } = fields;
    if (model) {
        application.service = `${model}, Комплектация ${application.service}, мотор ${motor}`;
    }

    submitRequestButton.disabled = true;
    try {
        const response = await fetch('/api/contact', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(application),
        });

        if (response.ok) {
            requestForm.reset();
            bootstrap.Modal.getOrCreateInstance(document.getElementById('requestModal')).hide();
            alert('Заявка отправлена!');
        } else {
            const message = response.headers.get('Content-Type')?.startsWith('text/plain')
                ? await response.text()
                : 'Проверьте данные заявки и попробуйте ещё раз.';
            alert(message);
        }
    } catch {
        alert('Не удалось связаться с сервером. Попробуйте ещё раз.');
    } finally {
        submitRequestButton.disabled = false;
    }
});
