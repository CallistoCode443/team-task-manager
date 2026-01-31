let currentTeamId = null;
let userTeams = [];

const teamSwitcher = document.getElementById('teamSwitcher');
const teamSwitcherIcon = document.getElementById('teamSwitcherIcon');
const teamsDropdown = document.getElementById('teamsDropdown');
const teamsList = document.getElementById('teamsList');
const teamsCount = document.getElementById('teamsCount');
const createTeamBtn = document.getElementById('createTeamBtn');
const createTeamForm = document.getElementById('createTeamForm');
const userMenu = document.querySelector('.user-menu');
const userDropdown = document.getElementById('userDropdown');
const userDropdownIcon = document.getElementById('userDropdownIcon');

async function authenticatedFetch(url, options = {}) {
    let token = sessionStorage.getItem('accessToken');

    const headers = {
        ...options.headers,
        'Authorization': 'Bearer ' + token
    };

    let response = await fetch(url, { ...options, headers });

    if (response.status === 401 || response.status === 403) {
        const refreshResponse = await fetch('/api/auth/refresh', {
            method: 'POST',
            credentials: 'include'
        });

        if (refreshResponse.ok) {
            const data = await refreshResponse.json();
            sessionStorage.setItem('accessToken', data.accessToken);

            headers['Authorization'] = 'Bearer ' + data.accessToken;
            response = await fetch(url, { ...options, headers });
        } else {
            window.location.href = '/login';
            throw new Error('Authentication failed');
        }
    }

    return response;
}

async function loadUserData() {
    try {
        const userResponse = await authenticatedFetch('/api/users/me');

        if (!userResponse.ok) {
            throw new Error(`HTTP ${userResponse.status} on /me`);
        }

        const userData = await userResponse.json();
        document.getElementById('username').textContent = userData.username;

        const membershipsResponse = await authenticatedFetch('/api/teams/my');

        if (!membershipsResponse.ok) {
            console.warn('Failed to load memberships');
            return;
        }

        const memberships = await membershipsResponse.json();

        displayMemberships(memberships);

    } catch (error) {
        console.error('Failed to load user data: ', error);
    }
}

async function loadUserData() {
    try {
        const userResponse = await authenticatedFetch('/api/users/me');

        if (!userResponse.ok) {
            throw new Error(`HTTP ${userResponse.status} on /me`);
        }

        const userData = await userResponse.json();
        document.getElementById('username').textContent = userData.username;

        const membershipsResponse = await authenticatedFetch('/api/teams/my');

        if (!membershipsResponse.ok) {
            console.warn('Failed to load memberships');
            return;
        }

        const memberships = await membershipsResponse.json();
        userTeams = memberships;

        if (memberships.length > 0) {
            currentTeamId = memberships[0].teamId;
        }

        renderTeams(memberships);

    } catch (error) {
        console.error('Failed to load user data:', error);
    }
}

function renderTeams(teams) {
    if (!teamsList) return;

    teamsList.innerHTML = '';

    teams.forEach(team => {
        const roleClass = `role-${team.role.toLowerCase()}`;
        const roleText = team.role === 'OWNER' ? 'Владелец' :
            team.role === 'ADMIN' ? 'Админ' : 'Участник';

        const teamItem = document.createElement('div');
        teamItem.className = `team-item ${team.teamId === currentTeamId ? 'active' : ''}`;
        teamItem.dataset.teamId = team.teamId;
        teamItem.innerHTML = `
            <div class="team-item-info">
                <div class="team-item-name">${team.teamName}</div>
                <div class="team-item-meta">
                    <span class="${roleClass}">${roleText}</span>
                </div>
            </div>
            <button class="team-action-btn" onclick="openInviteModal()" title="Пригласить участников">
                <i class="fas fa-user-plus"></i>
            </button>
        `;

        teamsList.appendChild(teamItem);
    });

    const createBtn = document.createElement('button');
    createBtn.className = 'create-team-btn';
    createBtn.id = 'createTeamBtn';
    createBtn.innerHTML = '<i class="fas fa-plus-circle"></i> Создать новую команду';
    createBtn.addEventListener('click', () => {
        openCreateTeamModal();
        teamsDropdown.classList.remove('active');
        teamSwitcher.classList.remove('active');
    });
    teamsList.appendChild(createBtn);

    const pluralForm = teams.length % 10 === 1 && teams.length % 100 !== 11 ? 'а' :
        teams.length % 10 >= 2 && teams.length % 10 <= 4 &&
            (teams.length % 100 < 10 || teams.length % 100 >= 20) ? 'ы' : '';
    teamsCount.textContent = `${teams.length} команд${pluralForm}`;

    if (currentTeamId) {
        updateCurrentTeamDisplay();
    }
}

function updateCurrentTeamDisplay() {
    const currentTeam = userTeams.find(t => t.teamId === currentTeamId);
    if (!currentTeam) return;

    const roleClass = `role-${currentTeam.role.toLowerCase()}`;
    const roleText = currentTeam.role === 'OWNER' ? 'Владелец' :
        currentTeam.role === 'ADMIN' ? 'Админ' : 'Участник';

    const teamNameEl = document.querySelector('.current-team .team-name');
    const teamRoleEl = document.querySelector('.current-team .team-role');

    if (teamNameEl) teamNameEl.textContent = currentTeam.teamName;
    if (teamRoleEl) {
        teamRoleEl.textContent = roleText;
        teamRoleEl.className = `team-role ${roleClass}`;
    }
}

function selectTeam(teamId) {
    currentTeamId = parseInt(teamId);

    document.querySelectorAll('.team-item').forEach(item => {
        item.classList.remove('active');
    });

    const selectedTeam = document.querySelector(`.team-item[data-team-id="${teamId}"]`);
    if (selectedTeam) {
        selectedTeam.classList.add('active');
    }

    updateCurrentTeamDisplay();
    loadTeamData(teamId);
}

function loadTeamData(teamId) {
    console.log(`Загружаем данные для команды ID: ${teamId}`);
    // Здесь будет загрузка задач, участников и т.д.
}

if (teamSwitcher) {
    teamSwitcher.addEventListener('click', function (e) {
        e.stopPropagation();
        teamsDropdown.classList.toggle('active');
        teamSwitcher.classList.toggle('active');
        teamSwitcherIcon.classList.toggle('fa-chevron-down');
        teamSwitcherIcon.classList.toggle('fa-chevron-up');
    });
}

if (userMenu) {
    userMenu.addEventListener('click', function (e) {
        e.stopPropagation();
        userDropdown.classList.toggle('active');
        userDropdownIcon.classList.toggle('fa-angle-up');
    })
}

document.addEventListener('click', function (e) {
    if (userMenu && userDropdown &&
        !userMenu.contains(e.target) &&
        !userDropdown.contains(e.target)) {
        userDropdown.classList.remove('active');
        userDropdownIcon.classList.remove('fa-angle-up');
        userDropdownIcon.classList.add('fa-angle-down');
    }
});

async function logout() {
    try {
        await fetch('/api/auth/logout', {
            method: 'POST',
            credentials: 'include'
        });

        sessionStorage.removeItem('accessToken');
        window.location.href = '/login';
    } catch (error) {
        console.error('Failed to logout:', error);
        window.location.href = '/login';
    }
}

if (teamsList) {
    teamsList.addEventListener('click', function (e) {
        const teamItem = e.target.closest('.team-item');
        if (!teamItem) return;

        const teamId = teamItem.dataset.teamId;
        selectTeam(teamId);

        teamsDropdown.classList.remove('active');
        teamSwitcher.classList.remove('active');
        teamSwitcherIcon.classList.remove('fa-chevron-up');
        teamSwitcherIcon.classList.add('fa-chevron-down');
    });
}

document.addEventListener('click', function (e) {
    if (teamSwitcher && teamsDropdown &&
        !teamSwitcher.contains(e.target) &&
        !teamsDropdown.contains(e.target)) {
        teamsDropdown.classList.remove('active');
        teamSwitcher.classList.remove('active');
        teamSwitcherIcon.classList.remove('fa-chevron-up');
        teamSwitcherIcon.classList.add('fa-chevron-down');
    }
});

function openCreateTeamModal() {
    const modal = document.getElementById('createTeamModal');
    modal.classList.add('active');
    document.getElementById('teamNameInput').focus();
}

function closeCreateTeamModal() {
    const modal = document.getElementById('createTeamModal');
    modal.classList.remove('active');
    document.getElementById('createTeamForm').reset();
    document.getElementById('createTeamError').style.display = 'none';
}

document.addEventListener('click', function (e) {
    const modal = document.getElementById('createTeamModal');
    if (e.target === modal) {
        closeCreateTeamModal();
    }
});

async function createTeam(teamName) {
    try {
        const response = await authenticatedFetch('/api/teams/create', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({ name: teamName })
        });

        if (response.ok) {
            const teamId = await response.json();

            closeCreateTeamModal();

            await loadUserData();

            alert(`Команда "${teamName}" успешно создана!`);

            return teamId;
        } else {
            const error = await response.json();
            throw new Error(error.message || 'Ошибка создания команды');
        }
    } catch (error) {
        console.error('Failed to create team:', error);
        const errorDiv = document.getElementById('createTeamError');
        errorDiv.textContent = error.message || 'Не удалось создать команду';
        errorDiv.style.display = 'block';
    }
}

if (createTeamForm) {
    createTeamForm.addEventListener('submit', async function (e) {
        e.preventDefault();

        const teamName = document.getElementById('teamNameInput').value.trim();

        if (!teamName) {
            const errorDiv = document.getElementById('createTeamError');
            errorDiv.textContent = 'Введите название команды';
            errorDiv.style.display = 'block';
            return;
        }

        await createTeam(teamName);
    });
}

async function openInviteModal() {
    document.getElementById('inviteModal').classList.add('active');
    document.getElementById('teamsDropdown').classList.remove('active');

    await loadActiveInvites(currentTeamId);
}

function closeInviteModal() {
    document.getElementById('inviteModal').classList.remove('active');
}

async function copyInviteLink() {
    const linkInput = document.getElementById('inviteLink');
    try {
        linkInput.select();

        await navigator.clipboard.writeText(linkInput.value);
    } catch (error) {
        console.error('Failed to clipboard', error);
    }
}

async function generateInvite() {
    let maxUses = document.getElementById('linkMaxUses').value;
    let expiresInDays = document.getElementById('linkExpiry').value;

    maxUses = maxUses === "0" ? null : parseInt(maxUses);
    const expiresInHours = expiresInDays === "0" ? null : parseInt(expiresInDays) * 24;

    await createInviteLink(currentTeamId, maxUses, expiresInHours);
}

async function createInviteLink(teamId, maxUses, expiresInHours) {
    const response = await authenticatedFetch(`/api/teams/${teamId}/invites`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ maxUses, expiresInHours })
    });

    const invite = await response.json();

    const inviteLink = document.getElementById('inviteLink');
    inviteLink.value = invite.fullUrl;
    await loadActiveInvites(currentTeamId);

    console.log(`Invite link: ${invite.fullUrl}\nExpires: ${invite.expiresAt || 'Never'}\nMax uses: ${invite.maxUses || 'Unlimited'}`)
}

async function loadActiveInvites(teamId) {
    const response = await authenticatedFetch(`/api/teams/${teamId}/invites`);
    const invites = await response.json();

    const container = document.getElementById('activeLinks');

    container.querySelectorAll('.active-link-item').forEach(el => el.remove());

    invites.forEach(invite => {
        const item = createInviteElement(invite);
        container.appendChild(item);
    });
}

function createInviteElement(invite) {
    const div = document.createElement('div');
    div.className = 'active-link-item';

    const expiresIn = invite.expiresAt
        ? Math.ceil((new Date(invite.expiresAt) - Date.now()) / (1000 * 60 * 60 * 24))
        : '∞';

    const maxUsesText = invite.maxUses ? `Лимит: ${invite.maxUses}` : 'Без лимита';

    div.innerHTML = `
        <div class="active-link-info">
            <div class="active-link-code">${invite.token}</div>
            <div class="active-link-meta">
                Использована ${invite.currentUses} раз • ${maxUsesText} • Истекает через ${expiresIn} дней
            </div>
        </div>
        <button class="btn-icon-danger" onclick="revokeLink(${invite.id})" title="Отозвать">
            <i class="fas fa-trash"></i>
        </button>
    `;
    return div;
}

async function revokeLink(inviteId) {
    if (!confirm('Отозвать ссылку?')) return;

    await authenticatedFetch(`/api/teams/${currentTeamId}/invites/${inviteId}`, {
        method: 'DELETE'
    });

    await loadActiveInvites(currentTeamId);
}

document.addEventListener('DOMContentLoaded', function () {
    loadUserData();
});