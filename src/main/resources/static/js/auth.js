document.addEventListener('DOMContentLoaded', async () => {
    // Redirect immediately if user already has an active session
    try {
        const user = await apiRequest('/api/auth/me');
        redirectByRole(user.role);
        return;
    } catch (_) {
        // Not logged in yet; show login screen
    }

    const tabLoginBtn = document.getElementById('tabLoginBtn');
    const tabRegisterBtn = document.getElementById('tabRegisterBtn');
    const loginSection = document.getElementById('loginSection');
    const registerSection = document.getElementById('registerSection');

    tabLoginBtn.addEventListener('click', () => {
        clearBanner('authBanner');
        tabLoginBtn.classList.add('active');
        tabRegisterBtn.classList.remove('active');
        loginSection.classList.remove('hidden');
        registerSection.classList.add('hidden');
    });

    tabRegisterBtn.addEventListener('click', () => {
        clearBanner('authBanner');
        tabRegisterBtn.classList.add('active');
        tabLoginBtn.classList.remove('active');
        registerSection.classList.remove('hidden');
        loginSection.classList.add('hidden');
    });

    document.getElementById('fillStudentBtn').addEventListener('click', () => {
        document.getElementById('loginEmail').value = 'aarav.sharma@campus.edu';
        document.getElementById('loginPassword').value = 'Password@123';
    });

    document.getElementById('fillIneligibleBtn').addEventListener('click', () => {
        document.getElementById('loginEmail').value = 'siddharth.das@campus.edu';
        document.getElementById('loginPassword').value = 'Password@123';
    });

    document.getElementById('fillOfficerBtn').addEventListener('click', () => {
        document.getElementById('loginEmail').value = 'officer1@campus.edu';
        document.getElementById('loginPassword').value = 'Password@123';
    });

    document.getElementById('loginForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        clearBanner('authBanner');
        try {
            const user = await apiRequest('/api/auth/login', {
                method: 'POST',
                body: JSON.stringify({
                    email: document.getElementById('loginEmail').value.trim(),
                    password: document.getElementById('loginPassword').value
                })
            });
            redirectByRole(user.role);
        } catch (err) {
            showBanner('authBanner', err.message, 'error');
        }
    });

    document.getElementById('registerForm').addEventListener('submit', async (e) => {
        e.preventDefault();
        clearBanner('authBanner');
        const payload = {
            fullName: document.getElementById('regName').value.trim(),
            rollNumber: document.getElementById('regRoll').value.trim(),
            email: document.getElementById('regEmail').value.trim(),
            password: document.getElementById('regPassword').value,
            department: document.getElementById('regDept').value.trim(),
            graduationYear: Number(document.getElementById('regGradYear').value),
            phone: document.getElementById('regPhone').value.trim(),
            tenthPercentage: Number(document.getElementById('regTenth').value),
            twelfthPercentage: Number(document.getElementById('regTwelfth').value),
            ugPercentage: Number(document.getElementById('regUgPct').value),
            ugCgpa: Number(document.getElementById('regCgpa').value),
            activeBacklogs: Number(document.getElementById('regBacklogs').value),
            skills: document.getElementById('regSkills').value.trim()
        };

        try {
            const user = await apiRequest('/api/auth/register', {
                method: 'POST',
                body: JSON.stringify(payload)
            });
            redirectByRole(user.role);
        } catch (err) {
            showBanner('authBanner', err.message, 'error');
        }
    });
});

function redirectByRole(role) {
    if (role === 'PLACEMENT_OFFICER') {
        window.location.href = '/officer.html';
    } else {
        window.location.href = '/student.html';
    }
}
