const PIPELINE_ROUNDS = ['APPLIED', 'APTITUDE', 'TECHNICAL', 'INTERVIEW', 'SELECTED'];

document.addEventListener('DOMContentLoaded', async () => {
    try {
        const user = await apiRequest('/api/auth/me');
        if (user.role !== 'STUDENT') {
            window.location.href = '/officer.html';
            return;
        }
        document.getElementById('studentIdentity').textContent = `${user.fullName} (${user.email})`;
    } catch (_) {
        window.location.href = '/index.html';
        return;
    }

    document.getElementById('logoutBtn').addEventListener('click', logoutUser);

    // Tab switching
    document.querySelectorAll('.tab-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
            document.querySelectorAll('.tab-panel').forEach(p => p.classList.add('hidden'));
            btn.classList.add('active');
            document.getElementById(btn.dataset.tab).classList.remove('hidden');
        });
    });

    document.getElementById('eligibleOnlyToggle').addEventListener('change', loadDrives);
    document.getElementById('refreshDrivesBtn').addEventListener('click', loadDrives);
    document.getElementById('refreshAppsBtn').addEventListener('click', loadMyApplications);
    document.getElementById('profileForm').addEventListener('submit', saveProfile);

    await Promise.all([loadProfile(), loadDrives(), loadMyApplications()]);
});

async function loadProfile() {
    try {
        const p = await apiRequest('/api/students/me');
        document.getElementById('profileRollBadge').textContent = `Roll: ${p.rollNumber}`;
        document.getElementById('profName').value = p.fullName || '';
        document.getElementById('profDept').value = p.department || '';
        document.getElementById('profGradYear').value = p.graduationYear || 2027;
        document.getElementById('profTenth').value = p.tenthPercentage;
        document.getElementById('profTwelfth').value = p.twelfthPercentage;
        document.getElementById('profUgPct').value = p.ugPercentage;
        document.getElementById('profCgpa').value = p.ugCgpa;
        document.getElementById('profBacklogs').value = p.activeBacklogs;
        document.getElementById('profPhone').value = p.phone || '';
        document.getElementById('profSkills').value = p.skills || '';
    } catch (err) {
        showBanner('studentBanner', err.message, 'error');
    }
}

async function saveProfile(e) {
    e.preventDefault();
    clearBanner('studentBanner');
    const payload = {
        fullName: document.getElementById('profName').value.trim(),
        department: document.getElementById('profDept').value.trim(),
        graduationYear: Number(document.getElementById('profGradYear').value),
        tenthPercentage: Number(document.getElementById('profTenth').value),
        twelfthPercentage: Number(document.getElementById('profTwelfth').value),
        ugPercentage: Number(document.getElementById('profUgPct').value),
        ugCgpa: Number(document.getElementById('profCgpa').value),
        activeBacklogs: Number(document.getElementById('profBacklogs').value),
        phone: document.getElementById('profPhone').value.trim(),
        skills: document.getElementById('profSkills').value.trim()
    };

    try {
        await apiRequest('/api/students/me', {
            method: 'PUT',
            body: JSON.stringify(payload)
        });
        showBanner('studentBanner', 'Profile updated! Drive eligibility has been refreshed.', 'success');
        await loadDrives();
    } catch (err) {
        showBanner('studentBanner', err.message, 'error');
    }
}

async function loadDrives() {
    const eligibleOnly = document.getElementById('eligibleOnlyToggle').checked;
    const container = document.getElementById('drivesList');
    container.innerHTML = '<p>Loading drives...</p>';

    try {
        const drives = await apiRequest(`/api/drives?eligibleOnly=${eligibleOnly}`);
        if (!drives.length) {
            container.innerHTML = '<p>No matching open drives found.</p>';
            return;
        }

        container.innerHTML = drives.map(d => {
            let statusBadge = '';
            if (d.alreadyApplied) {
                statusBadge = '<span class="badge badge-info">Applied</span>';
            } else if (d.eligible) {
                statusBadge = '<span class="badge badge-success">Eligible</span>';
            } else {
                statusBadge = '<span class="badge badge-danger">Ineligible</span>';
            }

            const reasonsHtml = (!d.eligible && d.ineligibilityReasons && d.ineligibilityReasons.length)
                ? `<ul class="reasons-list">${d.ineligibilityReasons.map(r => `<li>${escapeHtml(r)}</li>`).join('')}</ul>`
                : '';

            const disabledAttr = (!d.eligible || d.alreadyApplied) ? 'disabled' : '';
            const btnLabel = d.alreadyApplied ? 'Already Applied' : (d.eligible ? 'Apply Now' : 'Not Eligible');

            return `
                <article class="drive-card">
                    <div>
                        <div class="card-header" style="margin-bottom:0.4rem;">
                            <strong>${escapeHtml(d.companyName)}</strong>
                            ${statusBadge}
                        </div>
                        <div style="font-weight:700;font-size:1.03rem;margin-bottom:0.4rem;">
                            ${escapeHtml(d.jobRole)} &bull; ${escapeHtml(d.packageLpa)} LPA
                        </div>
                        <div class="drive-meta">
                            <span>Location: ${escapeHtml(d.jobLocation)}</span>
                            <span>Drive Date: ${escapeHtml(d.driveDate)} | Deadline: ${escapeHtml(d.applicationDeadline)}</span>
                            <span>Criteria: 10th &ge; ${d.minTenthPct}%, 12th &ge; ${d.minTwelfthPct}%, UG &ge; ${d.minUgPct}%, Backlogs &le; ${d.maxAllowedBacklogs}</span>
                        </div>
                        ${reasonsHtml}
                    </div>
                    <button type="button" class="btn btn-primary apply-drive-btn"
                            data-drive-id="${d.id}" ${disabledAttr}>
                        ${btnLabel}
                    </button>
                </article>
            `;
        }).join('');

        container.querySelectorAll('.apply-drive-btn').forEach(btn => {
            btn.addEventListener('click', () => applyToDrive(Number(btn.dataset.driveId)));
        });
    } catch (err) {
        container.innerHTML = '';
        showBanner('studentBanner', err.message, 'error');
    }
}

async function applyToDrive(driveId) {
    clearBanner('studentBanner');
    try {
        const app = await apiRequest('/api/applications', {
            method: 'POST',
            body: JSON.stringify({ driveId })
        });
        showBanner('studentBanner', `Successfully applied to ${app.companyName} - ${app.jobRole}!`, 'success');
        await Promise.all([loadDrives(), loadMyApplications()]);
    } catch (err) {
        showBanner('studentBanner', err.message, 'error');
    }
}

async function loadMyApplications() {
    const container = document.getElementById('applicationsList');
    container.innerHTML = '<p>Loading applications...</p>';

    try {
        const apps = await apiRequest('/api/applications/my');
        if (!apps.length) {
            container.innerHTML = '<p>You have not applied to any drives yet.</p>';
            return;
        }

        container.innerHTML = apps.map(app => {
            const currentIdx = PIPELINE_ROUNDS.indexOf(app.currentRound);
            const stepsHtml = PIPELINE_ROUNDS.map((round, idx) => {
                let cls = 'pipeline-step';
                if (app.currentRound === 'SELECTED' && round === 'SELECTED') {
                    cls += ' current-selected';
                } else if (currentIdx >= idx && app.currentRound !== 'REJECTED') {
                    cls += ' done';
                }
                return `<span class="${cls}">${round}</span>`;
            }).join('');

            const rejectedPill = app.currentRound === 'REJECTED'
                ? '<span class="pipeline-step current-rejected">REJECTED</span>'
                : '';

            const historyHtml = (app.history || []).map(h => {
                const fromLabel = h.fromRound ? `${h.fromRound} &rarr; ` : '';
                const byLabel = h.changedByOfficerName ? ` (${escapeHtml(h.changedByOfficerName)})` : '';
                const remarkText = h.remarks ? `: ${escapeHtml(h.remarks)}` : '';
                return `<li><strong>${fromLabel}${h.toRound}</strong>${byLabel}${remarkText}</li>`;
            }).join('');

            return `
                <div class="card" style="box-shadow:none;">
                    <div class="card-header" style="margin-bottom:0.35rem;">
                        <div>
                            <strong>${escapeHtml(app.companyName)}</strong> — ${escapeHtml(app.jobRole)}
                            (${escapeHtml(app.packageLpa)} LPA)
                        </div>
                        <span class="badge round-${app.currentRound}">${app.currentRound}</span>
                    </div>
                    <div style="font-size:0.86rem;color:var(--text-muted);">
                        Remarks: ${escapeHtml(app.remarks || '—')}
                    </div>
                    <div class="pipeline">${stepsHtml}${rejectedPill}</div>
                    ${historyHtml ? `<ul class="history-list">${historyHtml}</ul>` : ''}
                </div>
            `;
        }).join('');
    } catch (err) {
        container.innerHTML = '';
        showBanner('studentBanner', err.message, 'error');
    }
}
