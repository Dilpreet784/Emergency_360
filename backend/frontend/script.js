
// ===== DUMMY DATA =====
const DUMMY_INCIDENTS = [
    {
        id: 'INC-001',
        title: 'Warehouse Fire — Industrial Zone',
        description: 'Multi-alarm fire reported at warehouse complex. Smoke visible from 2 miles. Multiple units dispatched.',
        location: '742 Industrial Blvd, Sector 7',
        type: 'Fire',
        severity: 'HIGH',
        status: 'active',
        reportedBy: 'dispatch@emergency360.com',
        timestamp: '2026-02-15T14:32:00Z',
    },
    {
        id: 'INC-002',
        title: 'Gas Leak — Residential Block',
        description: 'Natural gas odor detected by residents. Perimeter established 200ft radius. Evacuation in progress.',
        location: '156 Oak Street, Block C',
        type: 'Hazmat',
        severity: 'HIGH',
        status: 'active',
        reportedBy: 'unit-4@emergency360.com',
        timestamp: '2026-02-15T13:15:00Z',
    },
    {
        id: 'INC-003',
        title: 'Multi-Vehicle Collision — Highway 9',
        description: '4-car pileup on Highway 9 northbound. 3 injuries reported, 1 critical. Traffic diverted to Route 12.',
        location: 'Highway 9, Mile Marker 42',
        type: 'Medical',
        severity: 'MEDIUM',
        status: 'active',
        reportedBy: 'patrol-7@emergency360.com',
        timestamp: '2026-02-15T11:45:00Z',
    },
    {
        id: 'INC-004',
        title: 'Power Outage — Downtown Grid',
        description: 'Transformer failure affecting 12 city blocks. Backup generators activated at hospitals and shelters.',
        location: 'Downtown District, Grid Section 4',
        type: 'Infrastructure',
        severity: 'MEDIUM',
        status: 'active',
        reportedBy: 'ops-center@emergency360.com',
        timestamp: '2026-02-15T09:20:00Z',
    },
    {
        id: 'INC-005',
        title: 'Flooding — Riverside Park',
        description: 'River levels exceeded flood stage. Park areas submerged. Sandbag deployment completed.',
        location: 'Riverside Park, North Bank',
        type: 'Natural',
        severity: 'LOW',
        status: 'resolved',
        reportedBy: 'env-team@emergency360.com',
        timestamp: '2026-02-14T16:00:00Z',
    },
    {
        id: 'INC-006',
        title: 'Structural Damage — Parking Garage',
        description: 'Cracks observed on support pillars level 3. Building inspector on site. Area cordoned off.',
        location: '88 Center Ave, Parking Structure B',
        type: 'Infrastructure',
        severity: 'MEDIUM',
        status: 'resolved',
        reportedBy: 'eng-team@emergency360.com',
        timestamp: '2026-02-14T10:30:00Z',
    },
    {
        id: 'INC-007',
        title: 'Chemical Spill — Factory Road',
        description: 'Minor chemical spill contained in loading dock area. Hazmat crew completed cleanup. No injuries.',
        location: '200 Factory Road, Dock 5',
        type: 'Hazmat',
        severity: 'LOW',
        status: 'resolved',
        reportedBy: 'hazmat-1@emergency360.com',
        timestamp: '2026-02-13T14:45:00Z',
    },
];

const DUMMY_TEAM = [
    { id: 1, name: 'Capt. Sarah Mitchell', role: 'Incident Commander', status: 'on-duty', unit: 'Command Unit Alpha' },
    { id: 2, name: 'Lt. James Rodriguez', role: 'Fire Response Lead', status: 'on-duty', unit: 'Engine 7' },
    { id: 3, name: 'Dr. Emily Chen', role: 'Medical Director', status: 'on-duty', unit: 'Medic 3' },
    { id: 4, name: 'Sgt. Mike Patel', role: 'Security Coordinator', status: 'off-duty', unit: 'Patrol Unit 12' },
    { id: 5, name: 'Tech. Lisa Okonkwo', role: 'Hazmat Specialist', status: 'on-duty', unit: 'Hazmat Team Bravo' },
    { id: 6, name: 'Off. David Kim', role: 'Communications', status: 'off-duty', unit: 'Dispatch Center' },
];

// ===== STATE =====
let incidents = [...DUMMY_INCIDENTS];
let panicCount = 0;
let currentView = 'dashboard';
let selectedIncidentId = null;

// ===== AUTH FUNCTIONS =====

function switchTab(tab) {
    const loginTab = document.getElementById('login-tab');
    const registerTab = document.getElementById('register-tab');
    const loginForm = document.getElementById('login-form');
    const registerForm = document.getElementById('register-form');

    if (tab === 'login') {
        loginTab.classList.add('border-red-600', 'text-zinc-50');
        loginTab.classList.remove('border-transparent', 'text-zinc-500');
        registerTab.classList.remove('border-red-600', 'text-zinc-50');
        registerTab.classList.add('border-transparent', 'text-zinc-500');
        loginForm.classList.remove('hidden');
        registerForm.classList.add('hidden');
    } else {
        registerTab.classList.add('border-red-600', 'text-zinc-50');
        registerTab.classList.remove('border-transparent', 'text-zinc-500');
        loginTab.classList.remove('border-red-600', 'text-zinc-50');
        loginTab.classList.add('border-transparent', 'text-zinc-500');
        registerForm.classList.remove('hidden');
        loginForm.classList.add('hidden');
    }
    // Clear errors
    hideElement('login-error');
    hideElement('register-error');
    hideElement('register-success');
}

function handleLogin(e) {
    e.preventDefault();
    const email = document.getElementById('login-email').value.trim();
    const password = document.getElementById('login-password').value;

    if (!email || !password) {
        showError('login-error', 'Please enter email and password.');
        return;
    }

    // Simulate auth — store in localStorage
    const user = {
        email: email,
        name: email.split('@')[0],
        role: 'responder',
        loggedInAt: new Date().toISOString(),
    };
    localStorage.setItem('e360_user', JSON.stringify(user));
    localStorage.setItem('e360_password', password);

    showToast('Authentication successful. Redirecting...', 'success');
    setTimeout(() => {
        window.location.href = '/dashboard.html';
    }, 600);
}

function handleRegister(e) {
    e.preventDefault();
    const name = document.getElementById('register-name').value.trim();
    const email = document.getElementById('register-email').value.trim();
    const password = document.getElementById('register-password').value;
    const role = document.getElementById('register-role').value;

    if (!name || !email || !password) {
        showError('register-error', 'All fields are required.');
        return;
    }
    if (password.length < 6) {
        showError('register-error', 'Password must be at least 6 characters.');
        return;
    }

    // Simulate registration
    const user = { email, name, role, loggedInAt: new Date().toISOString() };
    localStorage.setItem('e360_user', JSON.stringify(user));
    localStorage.setItem('e360_password', password);

    showSuccess('register-success', 'Account created. Redirecting to dashboard...');
    setTimeout(() => {
        window.location.href = '/dashboard.html';
    }, 800);
}

function handleLogout() {
    localStorage.removeItem('e360_user');
    localStorage.removeItem('e360_password');
    window.location.href = '/login.html';
}

function togglePassword(inputId, btn) {
    const input = document.getElementById(inputId);
    const icon = btn.querySelector('i');
    if (input.type === 'password') {
        input.type = 'text';
        icon.className = 'ph ph-eye-slash text-lg';
    } else {
        input.type = 'password';
        icon.className = 'ph ph-eye text-lg';
    }
}

// ===== DASHBOARD INIT =====

function initDashboard() {
    const user = JSON.parse(localStorage.getItem('e360_user'));
    if (!user) return;

    // Set user info
    const avatarEl = document.getElementById('user-avatar');
    const nameEl = document.getElementById('user-name');
    const emailEl = document.getElementById('user-email');

    if (avatarEl) avatarEl.textContent = (user.name || user.email)[0].toUpperCase();
    if (nameEl) nameEl.textContent = user.name || 'Operator';
    if (emailEl) emailEl.textContent = user.email;

    updateStats();
    renderRecentIncidents();
    renderTeam();
    startClock();
    navigate('dashboard');
}

// ===== NAVIGATION =====

function navigate(view) {
    currentView = view;

    // Hide all view sections
    document.querySelectorAll('.view-section').forEach(s => s.classList.add('hidden'));

    // Show target
    const target = document.getElementById('view-' + view);
    if (target) target.classList.remove('hidden');

    // Update nav active state
    document.querySelectorAll('.nav-link').forEach(link => link.classList.remove('active'));
    const activeNav = document.querySelector(`[data-testid=\"nav-${view}\"]`);
    if (activeNav) activeNav.classList.add('active');

    // Update page title
    const titles = {
        dashboard: 'Dashboard',
        incidents: 'All Incidents',
        report: 'Report Incident',
        map: 'Incident Map',
        team: 'Response Team',
    };
    const titleEl = document.getElementById('page-title');
    if (titleEl) titleEl.textContent = titles[view] || 'Dashboard';

    // Render content for specific views
    if (view === 'incidents') renderAllIncidents();
    if (view === 'map') renderMapIncidents();

    // Close mobile sidebar
    closeSidebar();
}

function toggleSidebar() {
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebar-overlay');
    sidebar.classList.toggle('open');
    overlay.classList.toggle('hidden');
}

function closeSidebar() {
    const sidebar = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebar-overlay');
    if (sidebar) sidebar.classList.remove('open');
    if (overlay) overlay.classList.add('hidden');
}

// ===== STATS =====

function updateStats() {
    const total = incidents.length;
    const active = incidents.filter(i => i.status === 'active').length;
    const resolved = incidents.filter(i => i.status === 'resolved').length;

    setTextContent('stat-total', total);
    setTextContent('stat-active', active);
    setTextContent('stat-resolved', resolved);
    setTextContent('stat-panic', panicCount);

    const badge = document.getElementById('incident-badge');
    if (badge) badge.textContent = active;
}

// ===== RENDER INCIDENTS =====

function createIncidentCard(incident, compact) {
    const severityClass = {
        HIGH: 'severity-high',
        MEDIUM: 'severity-medium',
        LOW: 'severity-low',
    }[incident.severity] || '';

    const statusBadge = incident.status === 'active'
        ? '<span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-red-500/10 text-red-500 border border-red-500/20 uppercase tracking-wider\">Active</span>'
        : '<span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-500/10 text-emerald-500 border border-emerald-500/20 uppercase tracking-wider\">Resolved</span>';

    const severityBadge = {
        HIGH: '<span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-red-500/10 text-red-400 uppercase tracking-wider\">High</span>',
        MEDIUM: '<span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-amber-500/10 text-amber-400 uppercase tracking-wider\">Medium</span>',
        LOW: '<span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-emerald-500/10 text-emerald-400 uppercase tracking-wider\">Low</span>',
    }[incident.severity] || '';

    const timeAgo = getTimeAgo(incident.timestamp);
    const typeIcon = getTypeIcon(incident.type);

    const card = document.createElement('div');
    card.className = `incident-card bg-[#18181B] border border-zinc-800 rounded-md p-4 ${severityClass} hover:border-zinc-700 transition-colors cursor-pointer`;
    card.setAttribute('data-testid', `incident-card-${incident.id}`);
    card.onclick = () => openIncidentModal(incident.id);

    if (compact) {
        card.innerHTML = `
            <div class=\"flex items-start justify-between gap-3\">
                <div class=\"flex items-start gap-3 min-w-0\">
                    <div class=\"w-8 h-8 rounded-md bg-zinc-800 flex items-center justify-center flex-shrink-0 mt-0.5\">
                        <i class=\"${typeIcon} text-zinc-400\"></i>
                    </div>
                    <div class=\"min-w-0\">
                        <p class=\"font-semibold text-sm truncate\">${escapeHtml(incident.title)}</p>
                        <div class=\"flex items-center gap-2 mt-1 text-xs text-zinc-500\">
                            <i class=\"ph ph-map-pin\"></i>
                            <span class=\"truncate\">${escapeHtml(incident.location)}</span>
                        </div>
                    </div>
                </div>
                <div class=\"flex flex-col items-end gap-1 flex-shrink-0\">
                    ${statusBadge}
                    <span class=\"text-[10px] text-zinc-600 font-mono\">${timeAgo}</span>
                </div>
            </div>
        `;
    } else {
        card.innerHTML = `
            <div class=\"flex items-start justify-between gap-3 mb-3\">
                <div class=\"flex items-center gap-3\">
                    <div class=\"w-10 h-10 rounded-md bg-zinc-800 flex items-center justify-center flex-shrink-0\">
                        <i class=\"${typeIcon} text-zinc-400 text-lg\"></i>
                    </div>
                    <div>
                        <p class=\"font-semibold text-sm\">${escapeHtml(incident.title)}</p>
                        <span class=\"text-[10px] text-zinc-600 font-mono\">${incident.id} &middot; ${timeAgo}</span>
                    </div>
                </div>
                <div class=\"flex items-center gap-2 flex-shrink-0\">
                    ${severityBadge}
                    ${statusBadge}
                </div>
            </div>
            <p class=\"text-sm text-zinc-400 mb-3 line-clamp-2\">${escapeHtml(incident.description)}</p>
            <div class=\"flex items-center gap-4 text-xs text-zinc-500\">
                <span class=\"flex items-center gap-1\"><i class=\"ph ph-map-pin\"></i>${escapeHtml(incident.location)}</span>
                <span class=\"flex items-center gap-1\"><i class=\"ph ph-tag\"></i>${incident.type}</span>
            </div>
        `;
    }

    return card;
}

function renderRecentIncidents() {
    const container = document.getElementById('recent-incidents');
    if (!container) return;
    container.innerHTML = '';

    const recent = incidents.slice(0, 4);
    recent.forEach(incident => {
        container.appendChild(createIncidentCard(incident, true));
    });
}

function renderAllIncidents() {
    const container = document.getElementById('all-incidents');
    const noMsg = document.getElementById('no-incidents-msg');
    if (!container) return;

    const filtered = getFilteredIncidents();
    container.innerHTML = '';

    if (filtered.length === 0) {
        if (noMsg) noMsg.classList.remove('hidden');
        return;
    }

    if (noMsg) noMsg.classList.add('hidden');
    filtered.forEach(incident => {
        container.appendChild(createIncidentCard(incident, false));
    });
}

function filterIncidents() {
    renderAllIncidents();
}

function getFilteredIncidents() {
    const search = (document.getElementById('incident-search')?.value || '').toLowerCase();
    const statusFilter = document.getElementById('filter-status')?.value || 'all';
    const severityFilter = document.getElementById('filter-severity')?.value || 'all';

    return incidents.filter(inc => {
        const matchSearch = !search ||
            inc.title.toLowerCase().includes(search) ||
            inc.description.toLowerCase().includes(search) ||
            inc.location.toLowerCase().includes(search) ||
            inc.id.toLowerCase().includes(search);
        const matchStatus = statusFilter === 'all' || inc.status === statusFilter;
        const matchSeverity = severityFilter === 'all' || inc.severity === severityFilter;
        return matchSearch && matchStatus && matchSeverity;
    });
}

// ===== MAP VIEW =====

function renderMapIncidents() {
    const container = document.getElementById('map-incidents');
    if (!container) return;
    container.innerHTML = '';

    const active = incidents.filter(i => i.status === 'active');
    active.forEach(inc => {
        const div = document.createElement('div');
        div.className = 'bg-[#09090B] border border-zinc-800 rounded-md p-3 flex items-center gap-3';
        div.innerHTML = `
            <div class=\"w-3 h-3 rounded-full ${inc.severity === 'HIGH' ? 'bg-red-500' : inc.severity === 'MEDIUM' ? 'bg-amber-500' : 'bg-emerald-500'} flex-shrink-0 ${inc.severity === 'HIGH' ? 'status-on-duty' : ''}\"></div>
            <div class=\"min-w-0\">
                <p class=\"text-sm font-medium truncate\">${escapeHtml(inc.title)}</p>
                <p class=\"text-xs text-zinc-500 flex items-center gap-1\"><i class=\"ph ph-map-pin\"></i>${escapeHtml(inc.location)}</p>
            </div>
        `;
        container.appendChild(div);
    });

    if (active.length === 0) {
        container.innerHTML = '<p class=\"text-zinc-500 text-sm col-span-2 text-center py-4\">No active incidents</p>';
    }
}

// ===== TEAM VIEW =====

function renderTeam() {
    const container = document.getElementById('team-list');
    if (!container) return;
    container.innerHTML = '';

    DUMMY_TEAM.forEach(member => {
        const isOnDuty = member.status === 'on-duty';
        const card = document.createElement('div');
        card.className = 'bg-[#18181B] border border-zinc-800 rounded-md p-4 hover:border-zinc-700 transition-colors';
        card.setAttribute('data-testid', `team-member-${member.id}`);
        card.innerHTML = `
            <div class=\"flex items-center gap-3 mb-3\">
                <div class=\"w-10 h-10 rounded-full ${isOnDuty ? 'bg-emerald-600/20 border border-emerald-600/30' : 'bg-zinc-800 border border-zinc-700'} flex items-center justify-center text-sm font-bold ${isOnDuty ? 'text-emerald-500' : 'text-zinc-500'}\">
                    ${member.name.split(' ').map(n => n[0]).join('').slice(0, 2)}
                </div>
                <div>
                    <p class=\"font-semibold text-sm\">${escapeHtml(member.name)}</p>
                    <p class=\"text-xs text-zinc-500\">${member.role}</p>
                </div>
            </div>
            <div class=\"flex items-center justify-between text-xs\">
                <span class=\"text-zinc-500 font-mono\">${member.unit}</span>
                <span class=\"flex items-center gap-1.5\">
                    <span class=\"w-2 h-2 rounded-full ${isOnDuty ? 'bg-emerald-500 status-on-duty' : 'bg-zinc-600'}\"></span>
                    <span class=\"${isOnDuty ? 'text-emerald-500' : 'text-zinc-500'} uppercase tracking-wider font-semibold\">${member.status.replace('-', ' ')}</span>
                </span>
            </div>
        `;
        container.appendChild(card);
    });
}

// ===== INCIDENT MODAL =====

function openIncidentModal(id) {
    const incident = incidents.find(i => i.id === id);
    if (!incident) return;

    selectedIncidentId = id;
    const modal = document.getElementById('incident-modal');
    const titleEl = document.getElementById('modal-title');
    const contentEl = document.getElementById('modal-content');
    const resolveBtn = document.getElementById('modal-resolve-btn');

    titleEl.textContent = incident.title;

    const statusClass = incident.status === 'active'
        ? 'bg-red-500/10 text-red-500 border-red-500/20'
        : 'bg-emerald-500/10 text-emerald-500 border-emerald-500/20';

    contentEl.innerHTML = `
        <div class=\"flex items-center gap-2 flex-wrap\">
            <span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold ${statusClass} border uppercase tracking-wider\">${incident.status}</span>
            <span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-zinc-800 text-zinc-400 border border-zinc-700 uppercase tracking-wider\">${incident.severity}</span>
            <span class=\"inline-flex items-center px-2 py-0.5 rounded text-[10px] font-semibold bg-zinc-800 text-zinc-400 border border-zinc-700 uppercase tracking-wider\">${incident.type}</span>
        </div>
        <div>
            <label class=\"block text-xs tracking-widest uppercase font-semibold text-zinc-500 mb-1\">Description</label>
            <p class=\"text-sm text-zinc-300 leading-relaxed\">${escapeHtml(incident.description)}</p>
        </div>
        <div class=\"grid grid-cols-2 gap-4\">
            <div>
                <label class=\"block text-xs tracking-widest uppercase font-semibold text-zinc-500 mb-1\">Location</label>
                <p class=\"text-sm text-zinc-300 flex items-center gap-1\"><i class=\"ph ph-map-pin text-zinc-500\"></i>${escapeHtml(incident.location)}</p>
            </div>
            <div>
                <label class=\"block text-xs tracking-widest uppercase font-semibold text-zinc-500 mb-1\">Reported</label>
                <p class=\"text-sm text-zinc-300\">${formatTimestamp(incident.timestamp)}</p>
            </div>
        </div>
        <div>
            <label class=\"block text-xs tracking-widest uppercase font-semibold text-zinc-500 mb-1\">Reported By</label>
            <p class=\"text-sm text-zinc-300 font-mono\">${escapeHtml(incident.reportedBy)}</p>
        </div>
        <div>
            <label class=\"block text-xs tracking-widest uppercase font-semibold text-zinc-500 mb-1\">Incident ID</label>
            <p class=\"text-sm text-zinc-300 font-mono\">${incident.id}</p>
        </div>
    `;

    if (incident.status === 'resolved') {
        resolveBtn.classList.add('hidden');
    } else {
        resolveBtn.classList.remove('hidden');
    }

    modal.classList.remove('hidden');
}

function closeIncidentModal() {
    document.getElementById('incident-modal').classList.add('hidden');
    selectedIncidentId = null;
}

function resolveIncidentFromModal() {
    if (!selectedIncidentId) return;

    const idx = incidents.findIndex(i => i.id === selectedIncidentId);
    if (idx !== -1) {
        incidents[idx].status = 'resolved';
        showToast(`Incident ${selectedIncidentId} marked as resolved`, 'success');
        updateStats();
        renderRecentIncidents();
        if (currentView === 'incidents') renderAllIncidents();
        closeIncidentModal();
    }
}

// ===== REPORT INCIDENT =====

function handleReportIncident(e) {
    e.preventDefault();

    const title = document.getElementById('report-title').value.trim();
    const description = document.getElementById('report-description').value.trim();
    const location = document.getElementById('report-location').value.trim();
    const type = document.getElementById('report-type').value;
    const severity = document.querySelector('input[name=\"severity\"]:checked')?.value || 'MEDIUM';

    if (!title || !description || !location) {
        showToast('Please fill in all required fields', 'error');
        return;
    }

    const user = JSON.parse(localStorage.getItem('e360_user')) || {};
    const newIncident = {
        id: 'INC-' + String(incidents.length + 1).padStart(3, '0'),
        title,
        description,
        location,
        type,
        severity,
        status: 'active',
        reportedBy: user.email || 'anonymous',
        timestamp: new Date().toISOString(),
    };

    incidents.unshift(newIncident);

    showToast(`Incident ${newIncident.id} reported successfully`, 'success');
    updateStats();
    renderRecentIncidents();

    // Reset form
    document.getElementById('report-form').reset();
    // Re-check medium severity by default
    const mediumRadio = document.querySelector('input[name=\"severity\"][value=\"MEDIUM\"]');
    if (mediumRadio) mediumRadio.checked = true;

    // Switch to dashboard
    setTimeout(() => navigate('dashboard'), 500);
}

// ===== PANIC BUTTON =====

function triggerPanic() {
    document.getElementById('panic-modal').classList.remove('hidden');
}

function closePanicModal() {
    document.getElementById('panic-modal').classList.add('hidden');
}

function confirmPanic() {
    panicCount++;
    updateStats();
    closePanicModal();

    // Visual feedback — flash the border
    const main = document.querySelector('main');
    if (main) {
        main.classList.add('panic-active-border', 'border-2');
        setTimeout(() => {
            main.classList.remove('panic-active-border', 'border-2');
        }, 3000);
    }

    showToast('PANIC ALERT SENT to all nearby responders!', 'error');

    // Add a panic incident
    const user = JSON.parse(localStorage.getItem('e360_user')) || {};
    const panicIncident = {
        id: 'PNC-' + String(panicCount).padStart(3, '0'),
        title: 'PANIC ALERT — Emergency SOS',
        description: `Manual panic alert triggered by ${user.name || user.email || 'operator'}. Immediate response required.`,
        location: 'GPS location unavailable',
        type: 'Security',
        severity: 'HIGH',
        status: 'active',
        reportedBy: user.email || 'panic-system',
        timestamp: new Date().toISOString(),
    };
    incidents.unshift(panicIncident);
    updateStats();
    renderRecentIncidents();
}

// ===== CLOCK =====

function startClock() {
    function tick() {
        const el = document.getElementById('header-clock');
        if (el) el.textContent = new Date().toLocaleTimeString('en-US', { hour12: false });
    }
    tick();
    setInterval(tick, 1000);
}

// ===== TOAST SYSTEM =====

function showToast(message, type) {
    const container = document.getElementById('toast-container');
    if (!container) return;

    const colors = {
        success: 'border-emerald-600/30 bg-emerald-600/10',
        error: 'border-red-600/30 bg-red-600/10',
        info: 'border-zinc-600/30 bg-zinc-600/10',
    };
    const icons = {
        success: 'ph-fill ph-check-circle text-emerald-500',
        error: 'ph-fill ph-warning-circle text-red-500',
        info: 'ph-fill ph-info text-zinc-400',
    };

    const toast = document.createElement('div');
    toast.className = `toast ${colors[type] || colors.info} border rounded-md p-3 flex items-center gap-3 backdrop-blur-sm`;
    toast.setAttribute('data-testid', 'toast-message');
    toast.innerHTML = `
        <i class=\"${icons[type] || icons.info} text-lg flex-shrink-0\"></i>
        <span class=\"text-sm text-zinc-200 flex-1\">${escapeHtml(message)}</span>
        <button onclick=\"this.parentElement.remove()\" class=\"text-zinc-500 hover:text-zinc-300 flex-shrink-0\">
            <i class=\"ph ph-x text-sm\"></i>
        </button>
    `;

    container.appendChild(toast);

    setTimeout(() => {
        toast.classList.add('removing');
        setTimeout(() => toast.remove(), 250);
    }, 4000);
}

// ===== UTILITY FUNCTIONS =====

function showError(id, msg) {
    const el = document.getElementById(id);
    if (el) {
        el.textContent = msg;
        el.classList.remove('hidden');
    }
}

function showSuccess(id, msg) {
    const el = document.getElementById(id);
    if (el) {
        el.textContent = msg;
        el.classList.remove('hidden');
    }
}

function hideElement(id) {
    const el = document.getElementById(id);
    if (el) el.classList.add('hidden');
}

function setTextContent(id, text) {
    const el = document.getElementById(id);
    if (el) el.textContent = text;
}

function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str || '';
    return div.innerHTML;
}

function getTimeAgo(timestamp) {
    const diff = Date.now() - new Date(timestamp).getTime();
    const mins = Math.floor(diff / 60000);
    if (mins < 1) return 'just now';
    if (mins < 60) return `${mins}m ago`;
    const hours = Math.floor(mins / 60);
    if (hours < 24) return `${hours}h ago`;
    const days = Math.floor(hours / 24);
    return `${days}d ago`;
}

function formatTimestamp(ts) {
    return new Date(ts).toLocaleString('en-US', {
        month: 'short', day: 'numeric', year: 'numeric',
        hour: '2-digit', minute: '2-digit', hour12: true,
    });
}

function getTypeIcon(type) {
    const icons = {
        Fire: 'ph ph-fire',
        Medical: 'ph ph-heartbeat',
        Hazmat: 'ph ph-biohazard',
        Natural: 'ph ph-cloud-rain',
        Infrastructure: 'ph ph-buildings',
        Security: 'ph ph-shield-warning',
        Other: 'ph ph-warning-circle',
    };
    return icons[type] || 'ph ph-warning-circle';
}
