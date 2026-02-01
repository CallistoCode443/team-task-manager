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

    loadTasks();
    updateCurrentTeamDisplay();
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

    await createInviteLink(currentTeamId, 5, 24);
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

function openModal(modalId) {
    document.getElementById(modalId).classList.add('active');
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

let currentTab = 'my-tasks';
let currentStatus = null;
let currentPriority = null;
let allTasks = [];

async function loadTasks() {
    if (!currentTeamId) {
        console.warn('No team selected');
        return;
    }

    const params = new URLSearchParams({
        teamId: currentTeamId,
        tab: currentTab
    });

    if (currentStatus && currentStatus !== 'ALL') {
        params.append('status', currentStatus);
    }

    if (currentPriority && currentPriority !== 'ALL') {
        params.append('priority', currentPriority);
    }

    try {
        const response = await authenticatedFetch(`/api/tasks?${params.toString()}`);
        allTasks = await response.json();

        renderTasks(allTasks);
        updateTaskCounts();
    } catch (error) {
        console.error('Failed to load tasks:', error);
    }
}

function renderTasks(tasks) {
    const container = document.getElementById('tasksContainer');
    container.innerHTML = '';

    if (tasks.length === 0) {
        container.innerHTML = '<div class="no-tasks">Нет задач</div>';
        return;
    }

    tasks.forEach(task => {
        const card = createTaskCard(task);
        container.appendChild(card);
    });
}

function createTaskCard(task) {
    const card = document.createElement('div');
    card.className = `task-card priority-${task.priority.toLowerCase()}`;
    card.dataset.taskId = task.taskId;
    card.onclick = () => openTaskDetailModal(task.taskId);

    const statusClass = `status-${task.status.toLowerCase()}`;
    const statusText = task.status.replace('_', ' ');

    const assigneeName = task.assignedToUsername || 'Не назначено';
    const dueDate = task.dueDate ? new Date(task.dueDate).toLocaleDateString('ru-RU', {
        month: 'short',
        day: 'numeric',
        year: 'numeric'
    }) : 'Нет срока';

    card.innerHTML = `
        <div class="task-header">
            <div class="task-title">${escapeHtml(task.title)}</div>
            <div class="task-status ${statusClass}">${statusText}</div>
        </div>
        <div class="task-description">
            ${escapeHtml(task.description || 'Нет описания')}
        </div>
        <div class="task-footer">
            <div class="task-meta">
                <div class="task-assignee">
                    <img class="assignee-avatar" src="/images/unknown-user-avatar.webp" alt="Avatar">
                    <span>${escapeHtml(assigneeName)}</span>
                </div>
            </div>
            <div class="task-date">
                📅 ${dueDate}
            </div>
        </div>
    `;

    return card;
}

async function updateTaskCounts() {
    try {
        const [myTasks, createdTasks, allTeamTasksData] = await Promise.all([
            authenticatedFetch(`/api/tasks?teamId=${currentTeamId}&tab=my-tasks`).then(r => r.json()),
            authenticatedFetch(`/api/tasks?teamId=${currentTeamId}&tab=created-by-me`).then(r => r.json()),
            authenticatedFetch(`/api/tasks?teamId=${currentTeamId}&tab=all-tasks`).then(r => r.json())
        ]);

        document.getElementById('myTaskCount').textContent = myTasks.length;
        document.getElementById('createdTaskCount').textContent = createdTasks.length;
        document.getElementById('allTeamTasks').textContent = allTeamTasksData.length;
    } catch (error) {
        console.error('Failed to update task counts:', error);
    }
}

document.querySelectorAll('.tab').forEach(tab => {
    tab.addEventListener('click', function () {
        document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
        this.classList.add('active');

        currentTab = this.dataset.tab;
        loadTasks();
    });
});

document.querySelectorAll('.filter-btn[data-status]').forEach(btn => {
    btn.addEventListener('click', function () {
        document.querySelectorAll('.filter-btn[data-status]').forEach(b => b.classList.remove('active'));
        this.classList.add('active');

        currentStatus = this.dataset.status === 'ALL' ? null : this.dataset.status;
        loadTasks();
    });
});

document.getElementById('priorityFilter').addEventListener('change', function () {
    currentPriority = this.value === 'ALL' ? null : this.value;
    loadTasks();
});


document.getElementById('createTaskForm').addEventListener('submit', async function (e) {
    e.preventDefault();

    const formData = {
        teamId: currentTeamId,
        title: this.querySelector('input[placeholder="Enter task title..."]').value,
        description: this.querySelector('textarea').value || null,
        assignedToId: parseInt(this.querySelector('.form-select').value) || null,
        priority: this.querySelectorAll('.form-select')[1].value,
        dueDate: this.querySelector('input[type="date"]').value
            ? new Date(this.querySelector('input[type="date"]').value).toISOString()
            : null
    };

    try {
        const response = await authenticatedFetch('/api/tasks', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(formData)
        });

        if (response.ok) {
            closeModal('createTaskModal');
            this.reset();
            await loadTasks();
        } else {
            const error = await response.json();
            alert('Ошибка создания задачи: ' + (error.message || 'Неизвестная ошибка'));
        }
    } catch (error) {
        console.error('Failed to create task:', error);
        alert('Не удалось создать задачу');
    }
});


async function loadTeamMembers() {
    if (!currentTeamId) return;

    try {
        const response = await authenticatedFetch(`/api/teams/${currentTeamId}/members`);
        const members = await response.json();

        const select = document.querySelector('#createTaskForm .form-select');
        select.innerHTML = '<option value="">Select assignee...</option>';

        members.forEach(member => {
            const option = document.createElement('option');
            option.value = member.userId;
            option.textContent = member.username || member.email;
            select.appendChild(option);
        });
    } catch (error) {
        console.error('Failed to load team members:', error);
    }
}

async function openTaskDetailModal(taskId) {
    try {
        const response = await authenticatedFetch(`/api/tasks/${taskId}`);
        const task = await response.json();

        let modal = document.getElementById('taskDetailModal');
        if (!modal) {
            modal = createTaskDetailModal();
            document.body.appendChild(modal);
        }

        fillTaskDetailModal(task);
        modal.classList.add('active');
    } catch (error) {
        console.error('Failed to load task details:', error);
        alert('Не удалось загрузить задачу');
    }
}

function createTaskDetailModal() {
    const modal = document.createElement('div');
    modal.id = 'taskDetailModal';
    modal.className = 'modal-overlay';
    modal.innerHTML = `
        <div class="modal modal-large">
            <div class="modal-header">
                <h2 class="modal-title" id="taskDetailTitle"></h2>
                <button class="close-btn" onclick="closeModal('taskDetailModal')">×</button>
            </div>
            <div class="modal-body">
                <div class="task-detail-section">
                    <label class="form-label">Описание</label>
                    <p id="taskDetailDescription"></p>
                </div>
                <div class="task-detail-grid">
                    <div class="task-detail-section">
                        <label class="form-label">Статус</label>
                        <select id="taskDetailStatus" class="form-select">
                            <option value="TODO">To Do</option>
                            <option value="IN_PROGRESS">In Progress</option>
                            <option value="DONE">Done</option>
                        </select>
                    </div>
                    <div class="task-detail-section">
                        <label class="form-label">Приоритет</label>
                        <p id="taskDetailPriority"></p>
                    </div>
                    <div class="task-detail-section">
                        <label class="form-label">Исполнитель</label>
                        <p id="taskDetailAssignee"></p>
                    </div>
                    <div class="task-detail-section">
                        <label class="form-label">Создатель</label>
                        <p id="taskDetailCreator"></p>
                    </div>
                    <div class="task-detail-section">
                        <label class="form-label">Срок выполнения</label>
                        <p id="taskDetailDueDate"></p>
                    </div>
                    <div class="task-detail-section">
                        <label class="form-label">Создана</label>
                        <p id="taskDetailCreatedAt"></p>
                    </div>
                </div>
            </div>
            <div class="modal-footer">
                <button class="btn btn-danger" id="deleteTaskBtn">Удалить</button>
                <div>
                    <button class="btn btn-secondary" onclick="closeModal('taskDetailModal')">Закрыть</button>
                    <button class="btn btn-primary" id="updateTaskStatusBtn">Сохранить статус</button>
                </div>
            </div>
        </div>
    `;
    return modal;
}

function fillTaskDetailModal(task) {
    document.getElementById('taskDetailTitle').textContent = task.title;
    document.getElementById('taskDetailDescription').textContent = task.description || 'Нет описания';
    document.getElementById('taskDetailStatus').value = task.status;
    document.getElementById('taskDetailPriority').textContent = task.priority;
    document.getElementById('taskDetailAssignee').textContent = task.assignedToUsername || 'Не назначено';
    document.getElementById('taskDetailCreator').textContent = task.createdByUsername;
    document.getElementById('taskDetailDueDate').textContent = task.dueDate
        ? new Date(task.dueDate).toLocaleDateString('ru-RU')
        : 'Не указан';
    document.getElementById('taskDetailCreatedAt').textContent = new Date(task.createdAt).toLocaleString('ru-RU');

    document.getElementById('updateTaskStatusBtn').onclick = () => updateTaskStatus(task.taskId);
    document.getElementById('deleteTaskBtn').onclick = () => deleteTask(task.taskId);
}

async function updateTaskStatus(taskId) {
    const newStatus = document.getElementById('taskDetailStatus').value;

    try {
        const response = await authenticatedFetch(`/api/tasks/${taskId}/status`, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ newStatus })
        });

        if (response.ok) {
            closeModal('taskDetailModal');
            await loadTasks();
        } else {
            alert('Не удалось обновить статус');
        }
    } catch (error) {
        console.error('Failed to update status:', error);
        alert('Ошибка при обновлении статуса');
    }
}

async function deleteTask(taskId) {
    if (!confirm('Удалить эту задачу?')) return;

    try {
        const response = await authenticatedFetch(`/api/tasks/${taskId}`, {
            method: 'DELETE'
        });

        if (response.ok) {
            closeModal('taskDetailModal');
            await loadTasks();
        } else {
            alert('Не удалось удалить задачу');
        }
    } catch (error) {
        console.error('Failed to delete task:', error);
        alert('Ошибка при удалении задачи');
    }
}

function openModal(modalId) {
    const modal = document.getElementById(modalId);
    modal.classList.add('active');

    if (modalId === 'createTaskModal') {
        loadTeamMembers();
    }
}

function closeModal(modalId) {
    document.getElementById(modalId).classList.remove('active');
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

document.addEventListener('DOMContentLoaded', function () {
    loadUserData();
    if (currentTeamId) {
        loadTasks();
    }
});