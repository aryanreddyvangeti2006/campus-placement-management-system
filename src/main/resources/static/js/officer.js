let cachedDrives = [];

document.addEventListener('DOMContentLoaded', async () => {
    try {
        const user = await apiRequest('/api/auth/me');
        if (user.role !== 'PLACEMENT_OFFICER') {
            window.location.href = '/student.html';
            return;
        }
        document.getElementById('officerIdentity').textContent = `${user.fullName} (${user.email})`;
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
            if (btn.dataset.tab === 'reportsTab') {
                loadReports();
            }
        });
    });

    document.getElementById('toggleCompanyFormBtn').addEventListener('click', () => {
        document.getElementById('companyForm').classList.toggle('hidden');
    });
    document.getElementById('companyForm').addEventListener('submit', saveCompany);
    document.getElementById('driveForm').addEventListener('submit', saveDrive);
    document.getElementById('cancelEditDriveBtn').addEventListener('click', resetDriveForm);
    document.getElementById('refreshOfficerDrivesBtn').addEventListener('click', loadDrivesAndSelect);
    document.getElementById('loadApplicantsBtn').addEventListener('click', loadApplicants);
    document.getElementById('applicantDriveSelect').addEventListener('change', loadApplicants);
    document.getElementById('applicantRoundFilter').addEventListener('change', loadApplicants);
    document.getElementById('refreshReportsBtn').addEventListener('click', loadReports);
    document.getElementById('closeDialogBtn').addEventListener('click', () => {
        document.getElementById('infoDialog').close();
    });

    await loadCompanies();
    await loadDrivesAndSelect();
    await loadApplicants();
    await loadReports();
});

async function loadCompanies() {
    try {
        const companies = await apiRequest('/api/companies');
        const select = document.getElementById('driveCompany');
        select.innerHTML = companies.map(c =>
            `<option value="${c.id}">${escapeHtml(c.name)} (${escapeHtml(c.location)})</option>`
        ).join('');
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function saveCompany(e) {
    e.preventDefault();
    clearBanner('officerBanner');
    try {
        const created = await apiRequest('/api/companies', {
            method: 'POST',
            body: JSON.stringify({
                name: document.getElementById('compName').value.trim(),
                industry: document.getElementById('compIndustry').value.trim(),
                location: document.getElementById('compLocation').value.trim(),
                website: document.getElementById('compWebsite').value.trim(),
                description: document.getElementById('compDesc').value.trim()
            })
        });
        document.getElementById('companyForm').reset();
        document.getElementById('companyForm').classList.add('hidden');
        await loadCompanies();
        document.getElementById('driveCompany').value = created.id;
        showBanner('officerBanner', `Company '${created.name}' added.`, 'success');
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function loadDrivesAndSelect() {
    try {
        cachedDrives = await apiRequest('/api/drives');
        renderOfficerDrivesTable();

        const select = document.getElementById('applicantDriveSelect');
        const previousVal = select.value;
        select.innerHTML = cachedDrives.map(d =>
            `<option value="${d.id}">${escapeHtml(d.companyName)} — ${escapeHtml(d.jobRole)} (${d.status})</option>`
        ).join('');
        if (previousVal && cachedDrives.some(d => String(d.id) === previousVal)) {
            select.value = previousVal;
        }
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

function renderOfficerDrivesTable() {
    const tbody = document.getElementById('officerDrivesBody');
    if (!cachedDrives.length) {
        tbody.innerHTML = '<tr><td colspan="6">No drives created yet.</td></tr>';
        return;
    }

    tbody.innerHTML = cachedDrives.map(d => `
        <tr>
            <td>
                <strong>${escapeHtml(d.companyName)}</strong><br>
                ${escapeHtml(d.jobRole)}<br>
                <small style="color:var(--text-muted);">${escapeHtml(d.jobLocation)}</small>
            </td>
            <td>${escapeHtml(d.packageLpa)} LPA</td>
            <td>
                Drive: ${escapeHtml(d.driveDate)}<br>
                Deadline: ${escapeHtml(d.applicationDeadline)}
            </td>
            <td>10th &ge; ${d.minTenthPct}% | 12th &ge; ${d.minTwelfthPct}% | UG &ge; ${d.minUgPct}% | Backlogs &le; ${d.maxAllowedBacklogs}</td>
            <td><span class="badge status-${d.status}">${d.status}</span></td>
            <td>
                <div class="flex-row">
                    <button type="button" class="btn btn-primary btn-sm view-apps-btn" data-id="${d.id}">Applicants</button>
                    <button type="button" class="btn btn-secondary btn-sm eligible-students-btn" data-id="${d.id}">Eligible</button>
                    <button type="button" class="btn btn-secondary btn-sm edit-drive-btn" data-id="${d.id}">Edit</button>
                    ${d.status === 'OPEN'
                        ? `<button type="button" class="btn btn-danger btn-sm close-drive-btn" data-id="${d.id}">Close</button>`
                        : ''}
                </div>
            </td>
        </tr>
    `).join('');

    tbody.querySelectorAll('.view-apps-btn').forEach(btn => {
        btn.addEventListener('click', () => {
            document.getElementById('applicantDriveSelect').value = btn.dataset.id;
            document.querySelector('[data-tab="applicantsTab"]').click();
            loadApplicants();
        });
    });

    tbody.querySelectorAll('.eligible-students-btn').forEach(btn => {
        btn.addEventListener('click', () => showEligibleStudents(Number(btn.dataset.id)));
    });

    tbody.querySelectorAll('.edit-drive-btn').forEach(btn => {
        btn.addEventListener('click', () => startEditDrive(Number(btn.dataset.id)));
    });

    tbody.querySelectorAll('.close-drive-btn').forEach(btn => {
        btn.addEventListener('click', () => closeDrive(Number(btn.dataset.id)));
    });
}

function startEditDrive(driveId) {
    const d = cachedDrives.find(item => item.id === driveId);
    if (!d) return;
    document.getElementById('editingDriveId').value = d.id;
    document.getElementById('driveFormTitle').textContent = `Edit Drive #${d.id} (${d.companyName})`;
    document.getElementById('saveDriveBtn').textContent = 'Update Drive';
    document.getElementById('cancelEditDriveBtn').classList.remove('hidden');

    document.getElementById('driveCompany').value = d.companyId;
    document.getElementById('driveRole').value = d.jobRole;
    document.getElementById('drivePackage').value = d.packageLpa;
    document.getElementById('driveLocation').value = d.jobLocation;
    document.getElementById('driveDate').value = d.driveDate;
    document.getElementById('driveDeadline').value = d.applicationDeadline;
    document.getElementById('driveMin10').value = d.minTenthPct;
    document.getElementById('driveMin12').value = d.minTwelfthPct;
    document.getElementById('driveMinUg').value = d.minUgPct;
    document.getElementById('driveMaxBacklogs').value = d.maxAllowedBacklogs;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetDriveForm() {
    document.getElementById('driveForm').reset();
    document.getElementById('editingDriveId').value = '';
    document.getElementById('driveFormTitle').textContent = 'Create Recruitment Drive';
    document.getElementById('saveDriveBtn').textContent = 'Create Drive';
    document.getElementById('cancelEditDriveBtn').classList.add('hidden');
}

async function saveDrive(e) {
    e.preventDefault();
    clearBanner('officerBanner');
    const editingId = document.getElementById('editingDriveId').value;
    const payload = {
        companyId: Number(document.getElementById('driveCompany').value),
        jobRole: document.getElementById('driveRole').value.trim(),
        packageLpa: Number(document.getElementById('drivePackage').value),
        jobLocation: document.getElementById('driveLocation').value.trim(),
        driveDate: document.getElementById('driveDate').value,
        applicationDeadline: document.getElementById('driveDeadline').value,
        minTenthPct: Number(document.getElementById('driveMin10').value || 60),
        minTwelfthPct: Number(document.getElementById('driveMin12').value || 60),
        minUgPct: Number(document.getElementById('driveMinUg').value || 60),
        maxAllowedBacklogs: Number(document.getElementById('driveMaxBacklogs').value || 0)
    };

    try {
        if (editingId) {
            await apiRequest(`/api/drives/${editingId}`, {
                method: 'PUT',
                body: JSON.stringify(payload)
            });
            showBanner('officerBanner', 'Drive updated successfully.', 'success');
        } else {
            await apiRequest('/api/drives', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            showBanner('officerBanner', 'New drive created.', 'success');
        }
        resetDriveForm();
        await loadDrivesAndSelect();
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function closeDrive(driveId) {
    clearBanner('officerBanner');
    try {
        await apiRequest(`/api/drives/${driveId}/close`, { method: 'PATCH' });
        showBanner('officerBanner', `Drive #${driveId} closed.`, 'success');
        await loadDrivesAndSelect();
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function showEligibleStudents(driveId) {
    try {
        const students = await apiRequest(`/api/drives/${driveId}/eligible-students`);
        document.getElementById('dialogTitle').textContent = `Eligible Students (${students.length})`;
        if (!students.length) {
            document.getElementById('dialogBody').innerHTML = '<p>No students meet this drive\'s criteria.</p>';
        } else {
            document.getElementById('dialogBody').innerHTML = `
                <div class="table-wrap">
                    <table>
                        <thead><tr><th>Roll</th><th>Name</th><th>Dept</th><th>10/12/UG %</th><th>Backlogs</th></tr></thead>
                        <tbody>
                            ${students.map(s => `
                                <tr>
                                    <td>${escapeHtml(s.rollNumber)}</td>
                                    <td>${escapeHtml(s.fullName)}</td>
                                    <td>${escapeHtml(s.department)}</td>
                                    <td>${s.tenthPercentage} / ${s.twelfthPercentage} / ${s.ugPercentage}</td>
                                    <td>${s.activeBacklogs}</td>
                                </tr>
                            `).join('')}
                        </tbody>
                    </table>
                </div>
            `;
        }
        document.getElementById('infoDialog').showModal();
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function loadApplicants() {
    const driveId = document.getElementById('applicantDriveSelect').value;
    const round = document.getElementById('applicantRoundFilter').value;
    const tbody = document.getElementById('applicantsBody');

    if (!driveId) {
        tbody.innerHTML = '<tr><td colspan="5">Select a drive to view applicants.</td></tr>';
        return;
    }

    const url = round
        ? `/api/applications/drive/${driveId}?round=${encodeURIComponent(round)}`
        : `/api/applications/drive/${driveId}`;

    try {
        const apps = await apiRequest(url);
        if (!apps.length) {
            tbody.innerHTML = '<tr><td colspan="5">No applicants match the selected filter.</td></tr>';
            return;
        }

        tbody.innerHTML = apps.map(app => {
            const actionsHtml = (app.allowedNextRounds || []).map(nextRound => {
                const btnClass = nextRound === 'REJECTED' ? 'btn-danger' : 'btn-success';
                return `<button type="button" class="btn ${btnClass} btn-sm round-action-btn"
                                data-app-id="${app.id}" data-round="${nextRound}">
                            ${nextRound === 'REJECTED' ? 'Reject' : `Move &rarr; ${nextRound}`}
                        </button>`;
            }).join('');

            return `
                <tr>
                    <td>
                        <strong>${escapeHtml(app.studentName)}</strong><br>
                        <small>${escapeHtml(app.studentRollNumber)} &bull; ${escapeHtml(app.studentDepartment)}</small>
                    </td>
                    <td>
                        UG: <strong>${app.studentUgPercentage}%</strong> | Backlogs: ${app.studentActiveBacklogs}<br>
                        <small style="color:var(--text-muted);">${escapeHtml(app.studentSkills || '—')}</small>
                    </td>
                    <td>
                        <span class="badge round-${app.currentRound}">${app.currentRound}</span><br>
                        <button type="button" class="btn btn-secondary btn-sm view-history-btn"
                                style="margin-top:0.35rem;" data-app-id="${app.id}">
                            History (${(app.history || []).length})
                        </button>
                    </td>
                    <td>
                        <input type="text" class="remark-input" id="remark-${app.id}"
                               value="${escapeHtml(app.remarks || '')}" placeholder="Round remarks">
                    </td>
                    <td>
                        <div class="flex-row">
                            ${actionsHtml || '<span style="color:var(--text-muted);font-size:0.82rem;">Finalized</span>'}
                        </div>
                    </td>
                </tr>
            `;
        }).join('');

        tbody.querySelectorAll('.round-action-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const appId = Number(btn.dataset.appId);
                const targetRound = btn.dataset.round;
                const remarks = document.getElementById(`remark-${appId}`).value.trim();
                updateRound(appId, targetRound, remarks);
            });
        });

        tbody.querySelectorAll('.view-history-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                const app = apps.find(a => a.id === Number(btn.dataset.appId));
                if (!app) return;
                document.getElementById('dialogTitle').textContent = `History: ${app.studentName} (${app.companyName})`;
                document.getElementById('dialogBody').innerHTML = (app.history && app.history.length)
                    ? `<ul class="history-list">${app.history.map(h =>
                        `<li><strong>${h.fromRound ? `${h.fromRound} &rarr; ` : ''}${h.toRound}</strong> ` +
                        `by ${escapeHtml(h.changedByOfficerName)} — ${escapeHtml(h.remarks || 'No remarks')}</li>`
                    ).join('')}</ul>`
                    : '<p>No status history recorded.</p>';
                document.getElementById('infoDialog').showModal();
            });
        });
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function updateRound(applicationId, targetRound, remarks) {
    clearBanner('officerBanner');
    try {
        await apiRequest(`/api/applications/${applicationId}/round`, {
            method: 'PATCH',
            body: JSON.stringify({ targetRound, remarks })
        });
        showBanner('officerBanner', `Application #${applicationId} moved to ${targetRound}.`, 'success');
        await loadApplicants();
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}

async function loadReports() {
    try {
        const [topDrives, selectionRatio, appsPerDrive, noAppsStudents] = await Promise.all([
            apiRequest('/api/reports/top-drives'),
            apiRequest('/api/reports/selection-ratio'),
            apiRequest('/api/reports/applications-per-drive'),
            apiRequest('/api/reports/students-without-applications')
        ]);

        document.getElementById('topDrivesBody').innerHTML = topDrives.map(r => `
            <tr>
                <td><strong>${escapeHtml(r.companyName)}</strong> — ${escapeHtml(r.jobRole)}</td>
                <td>${r.packageLpa} LPA</td>
                <td>${r.totalApplicants}</td>
                <td>${r.selectedCount}</td>
            </tr>
        `).join('') || '<tr><td colspan="4">No data</td></tr>';

        document.getElementById('selectionRatioBody').innerHTML = selectionRatio.map(r => `
            <tr>
                <td><strong>${escapeHtml(r.companyName)}</strong></td>
                <td>${r.totalDrives}</td>
                <td>${r.totalApplicants}</td>
                <td>${r.totalSelected}</td>
                <td><strong>${r.selectionRatioPct}%</strong></td>
            </tr>
        `).join('') || '<tr><td colspan="5">No data</td></tr>';

        document.getElementById('appsPerDriveBody').innerHTML = appsPerDrive.map(r => `
            <tr>
                <td><strong>${escapeHtml(r.companyName)}</strong> — ${escapeHtml(r.jobRole)}</td>
                <td><span class="badge status-${r.driveStatus}">${r.driveStatus}</span></td>
                <td>${r.totalApplicants}</td>
                <td>${r.shortlistedCount}</td>
                <td>${r.selectedCount}</td>
                <td>${r.rejectedCount}</td>
            </tr>
        `).join('') || '<tr><td colspan="6">No data</td></tr>';

        document.getElementById('noAppsStudentsBody').innerHTML = noAppsStudents.map(s => `
            <tr>
                <td>${escapeHtml(s.rollNumber)}</td>
                <td>${escapeHtml(s.fullName)}</td>
                <td>${escapeHtml(s.email)}</td>
                <td>${escapeHtml(s.department)}</td>
                <td>${s.ugPercentage}%</td>
                <td>${s.activeBacklogs}</td>
            </tr>
        `).join('') || '<tr><td colspan="6">All students have applied to at least one drive.</td></tr>';
    } catch (err) {
        showBanner('officerBanner', err.message, 'error');
    }
}
