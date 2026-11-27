document.addEventListener('DOMContentLoaded', () => {
    document.querySelectorAll('[data-confirm]').forEach(el => {
        el.addEventListener('click', (e) => {
            const message = el.getAttribute('data-confirm');
            if (!confirm(message)) {
                e.preventDefault();
            }
        });
    });

    const statusSelect = document.getElementById('targetStatusSelect');
    const commentInput = document.getElementById('statusCommentInput');
    if (statusSelect && commentInput) {
        statusSelect.addEventListener('change', () => {
            if (statusSelect.value === 'RESOLVED') {
                commentInput.setAttribute('required', 'required');
                commentInput.placeholder = 'Опишите решение проблемы / Resolution summary...';
            } else {
                commentInput.removeAttribute('required');
            }
        });
    }
});
