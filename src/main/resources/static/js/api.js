/**
 * Shared fetch wrapper and DOM helpers for the Campus Placement portal.
 */
async function apiRequest(url, options = {}) {
    const config = {
        credentials: 'same-origin',
        headers: {
            'Content-Type': 'application/json',
            ...(options.headers || {})
        },
        ...options
    };

    const response = await fetch(url, config);
    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json') ? await response.json() : null;

    if (!response.ok) {
        let message = (data && data.message) ? data.message : `Request failed (${response.status})`;
        if (data && data.fieldErrors) {
            const details = Object.entries(data.fieldErrors)
                .map(([field, err]) => `${field}: ${err}`)
                .join(' | ');
            if (details) {
                message = details;
            }
        }
        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    return data;
}

function showBanner(elementId, message, type = 'error') {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.textContent = message;
    el.className = `alert ${type === 'success' ? 'alert-success' : 'alert-error'}`;
    el.classList.remove('hidden');
}

function clearBanner(elementId) {
    const el = document.getElementById(elementId);
    if (!el) return;
    el.classList.add('hidden');
    el.textContent = '';
}

function escapeHtml(value) {
    if (value === null || value === undefined) return '';
    return String(value)
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

async function logoutUser() {
    try {
        await apiRequest('/api/auth/logout', { method: 'POST' });
    } finally {
        window.location.href = '/index.html';
    }
}
