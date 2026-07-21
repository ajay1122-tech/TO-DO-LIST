// Backend API base URL — update this if your backend runs on a different host/port
const API_BASE = 'http://localhost:8080';

let currentUser   = null;
let currentFilter = 'all';
let authToken     = null;
let currentTodosCache  = [];
let editingTodoId      = null;
let allAdminUsers      = [];  // cache for admin user search

// ============================================================
// On page load — restore session from localStorage
// ============================================================

(function restoreSession() {
  const savedToken = localStorage.getItem('authToken');
  const savedUser  = localStorage.getItem('currentUser');
  if (savedToken && savedUser) {
    authToken   = savedToken;
    currentUser = JSON.parse(savedUser);
    enterApp();
  }
})();

// ============================================================
// Toast Notifications
// ============================================================

function showToast(message, type = 'info') {
  const icons = { success: '✅', error: '❌', info: 'ℹ️' };
  const container = document.getElementById('toast-container');
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.innerHTML = `<span class="toast-icon">${icons[type]}</span><span>${message}</span>`;
  container.appendChild(toast);
  setTimeout(() => {
    toast.classList.add('out');
    setTimeout(() => toast.remove(), 300);
  }, 3200);
}

// ============================================================
// Auth screen switching
// ============================================================

function showRegister() {
  document.getElementById('login-form').classList.add('hidden');
  document.getElementById('register-form').classList.remove('hidden');
  clearAuthError();
}

function showLogin() {
  document.getElementById('register-form').classList.add('hidden');
  document.getElementById('login-form').classList.remove('hidden');
  clearAuthError();
}

function showAuthError(message) {
  const el = document.getElementById('auth-error');
  el.textContent = message;
  el.classList.remove('hidden');
}

function clearAuthError() {
  const el = document.getElementById('auth-error');
  el.textContent = '';
  el.classList.add('hidden');
}

// ============================================================
// Generic API helper (includes JWT token)
// ============================================================

async function apiRequest(path, options = {}) {
  const headers = { 'Content-Type': 'application/json' };

  if (authToken) {
    headers['Authorization'] = 'Bearer ' + authToken;
  }

  const response = await fetch(API_BASE + path, { headers, ...options });

  if (response.status === 401 && authToken) {
    logout();
    showAuthError('Session expired. Please sign in again.');
    throw new Error('Session expired');
  }

  const contentType = response.headers.get('content-type') || '';
  const data = contentType.includes('application/json') ? await response.json() : null;

  if (!response.ok) {
    const message = (data && data.message) || 'Something went wrong';
    throw new Error(message);
  }

  return data;
}

// ============================================================
// Auth actions
// ============================================================

async function register() {
  clearAuthError();
  const name         = document.getElementById('reg-name').value.trim();
  const emailId      = document.getElementById('reg-email').value.trim();
  const password     = document.getElementById('reg-password').value;
  const mobileNumber = document.getElementById('reg-mobile').value.trim();

  const btn = document.getElementById('register-btn');
  btn.querySelector('span').textContent = 'Creating account…';
  btn.disabled = true;

  try {
    await apiRequest('/users/register', {
      method: 'POST',
      body: JSON.stringify({ name, emailId, password, mobileNumber }),
    });
    showLogin();
    document.getElementById('login-email').value = emailId;
    showToast('Account created! Please sign in.', 'success');
  } catch (err) {
    showAuthError(err.message);
  } finally {
    btn.querySelector('span').textContent = 'Create Account';
    btn.disabled = false;
  }
}

async function login() {
  clearAuthError();
  const emailId  = document.getElementById('login-email').value.trim();
  const password = document.getElementById('login-password').value;

  const btn = document.getElementById('login-btn');
  btn.querySelector('span').textContent = 'Signing in…';
  btn.disabled = true;

  try {
    const result = await apiRequest('/users/login', {
      method: 'POST',
      body: JSON.stringify({ emailId, password }),
    });
    authToken   = result.token;
    currentUser = result.user;
    localStorage.setItem('authToken', authToken);
    localStorage.setItem('currentUser', JSON.stringify(currentUser));
    enterApp();
  } catch (err) {
    showAuthError(err.message);
  } finally {
    btn.querySelector('span').textContent = 'Sign In';
    btn.disabled = false;
  }
}

function logout() {
  currentUser   = null;
  authToken     = null;
  currentFilter = 'all';
  allAdminUsers = [];
  localStorage.removeItem('authToken');
  localStorage.removeItem('currentUser');
  document.getElementById('app-screen').classList.add('hidden');
  document.getElementById('auth-screen').classList.remove('hidden');
  document.getElementById('login-password').value = '';
  document.getElementById('admin-tab-btn').classList.add('hidden');
  document.querySelectorAll('.filter-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.filter === 'all');
  });
  switchTab('todos');
}

function enterApp() {
  document.getElementById('auth-screen').classList.add('hidden');
  document.getElementById('app-screen').classList.remove('hidden');

  // User badge
  document.getElementById('user-name').textContent = currentUser.name;
  const avatar = document.getElementById('user-avatar');
  avatar.textContent = (currentUser.name || 'U').charAt(0).toUpperCase();

  // Show role badge if admin
  const isAdmin = currentUser.role === 'ROLE_ADMIN';
  const roleBadge = document.getElementById('user-role-badge');
  const adminTabBtn = document.getElementById('admin-tab-btn');

  if (isAdmin) {
    roleBadge.textContent = 'Admin';
    roleBadge.classList.remove('hidden');
    adminTabBtn.classList.remove('hidden');
  } else {
    roleBadge.classList.add('hidden');
    adminTabBtn.classList.add('hidden');
  }

  loadTodos();
}

// ============================================================
// Tab switching
// ============================================================

function switchTab(tabName) {
  document.querySelectorAll('.app-tab').forEach(tab => {
    const isActive = tab.dataset.tab === tabName;
    tab.classList.toggle('active', isActive);
    tab.setAttribute('aria-selected', isActive);
  });

  document.querySelectorAll('.tab-content').forEach(content => {
    content.classList.add('hidden');
  });
  document.getElementById(tabName + '-tab').classList.remove('hidden');

  if (tabName === 'todos') {
    loadTodos();
  } else if (tabName === 'shorturl') {
    loadShortUrls();
  } else if (tabName === 'admin') {
    loadAdminDashboard();
  }
}

// ============================================================
// Todo actions
// ============================================================

async function addTodo() {
  const title       = document.getElementById('todo-title').value.trim();
  const description = document.getElementById('todo-desc').value.trim();
  const dueDate     = document.getElementById('todo-due').value;

  if (!title || !description || !dueDate) {
    showToast('Please fill in the title, description, and due date.', 'error');
    return;
  }

  const btn = document.getElementById('add-todo-btn');
  btn.querySelector('span') ? (btn.querySelector('span').textContent = 'Adding…') : null;
  btn.disabled = true;

  try {
    await apiRequest(`/todos?userId=${currentUser.id}`, {
      method: 'POST',
      body: JSON.stringify({ title, description, dueDate }),
    });
    document.getElementById('todo-title').value = '';
    document.getElementById('todo-desc').value  = '';
    document.getElementById('todo-due').value   = '';
    showToast('Todo added successfully!', 'success');
    loadTodos();
  } catch (err) {
    showToast(err.message, 'error');
  } finally {
    btn.disabled = false;
    const span = btn.querySelector('span');
    if (span) span.textContent = 'Add Todo';
  }
}

function setFilter(filter) {
  currentFilter = filter;
  editingTodoId = null;
  document.querySelectorAll('.filter-btn').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.filter === filter);
    btn.setAttribute('aria-selected', btn.dataset.filter === filter);
  });
  loadTodos();
}

async function loadTodos() {
  const endpoints = {
    all:       `/todos?userId=${currentUser.id}`,
    pending:   `/todos/pending?userId=${currentUser.id}`,
    completed: `/todos/completed?userId=${currentUser.id}`,
    upcoming:  `/todos/upcoming?userId=${currentUser.id}`,
  };

  try {
    const todos = await apiRequest(endpoints[currentFilter]);
    currentTodosCache = todos;
    renderTodos(todos);
    if (currentFilter === 'all') {
      updateStatsBar(todos);
    }
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function updateStatsBar(todos) {
  const total     = todos.length;
  const pending   = todos.filter(t => t.status === 'PENDING').length;
  const completed = todos.filter(t => t.status === 'COMPLETED').length;
  const rate      = total > 0 ? Math.round((completed / total) * 100) : 0;

  document.getElementById('stat-total').textContent     = total;
  document.getElementById('stat-pending').textContent   = pending;
  document.getElementById('stat-completed').textContent = completed;
  document.getElementById('stat-rate').textContent      = rate + '%';
  document.getElementById('progress-fill').style.width  = rate + '%';
}

function filterTodosBySearch() {
  const query = (document.getElementById('todo-search').value || '').toLowerCase();
  const filtered = currentTodosCache.filter(t =>
    t.title.toLowerCase().includes(query) ||
    (t.description && t.description.toLowerCase().includes(query))
  );
  renderTodosFiltered(filtered);
}

function renderTodos(todos) {
  currentTodosCache = todos;
  renderTodosFiltered(todos);
}

function renderTodosFiltered(todos) {
  const list       = document.getElementById('todo-list');
  const emptyState = document.getElementById('empty-state');
  list.innerHTML = '';

  if (!todos || !todos.length) {
    emptyState.classList.remove('hidden');
    return;
  }

  emptyState.classList.add('hidden');

  const sorted = [...todos].sort((a, b) => b.id - a.id);

  sorted.forEach(todo => {
    const li = document.createElement('li');
    li.className = 'todo-item' + (todo.status === 'COMPLETED' ? ' completed' : '');

    if (todo.id === editingTodoId) {
      li.innerHTML = `
        <div class="todo-body" style="width:100%">
          <div class="form-row">
            <div class="input-group">
              <label>Title</label>
              <input type="text" id="edit-title-${todo.id}" value="${escapeHtml(todo.title)}">
            </div>
            <div class="input-group">
              <label>Due Date</label>
              <input type="date" id="edit-due-${todo.id}" value="${todo.dueDate}">
            </div>
          </div>
          <div class="input-group">
            <label>Description</label>
            <textarea id="edit-desc-${todo.id}" rows="2">${escapeHtml(todo.description)}</textarea>
          </div>
          <div style="display:flex;gap:8px;margin-top:4px">
            <button class="btn-primary" style="width:auto;padding:8px 18px" onclick="saveEditTodo(${todo.id})">💾 Save</button>
            <button class="btn-logout" onclick="cancelEditTodo()">Cancel</button>
          </div>
        </div>
      `;
    } else {
      const isCompleted = todo.status === 'COMPLETED';
      const statusClass = isCompleted ? 'status-completed' : 'status-pending';
      const statusLabel = isCompleted ? 'Completed' : 'Pending';

      li.innerHTML = `
        <div class="todo-check ${isCompleted ? 'checked' : ''}" onclick="${isCompleted ? '' : `markComplete(${todo.id})`}" title="${isCompleted ? 'Completed' : 'Mark complete'}">
          <svg width="12" height="12" viewBox="0 0 12 12" fill="none">
            <path d="M2 6.5L4.5 9L10 3" stroke="white" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <div class="todo-body">
          <div class="todo-title">${escapeHtml(todo.title)}</div>
          <div class="todo-desc">${escapeHtml(todo.description)}</div>
          <div class="todo-meta">
            <span class="todo-status ${statusClass}">${statusLabel}</span>
            <span class="todo-due">📅 ${todo.dueDate}</span>
          </div>
        </div>
        <div class="todo-actions" id="todo-actions-${todo.id}"></div>
      `;

      const actions = li.querySelector(`#todo-actions-${todo.id}`);

      if (!isCompleted) {
        const editBtn = document.createElement('button');
        editBtn.className = 'btn-icon';
        editBtn.title = 'Edit';
        editBtn.innerHTML = `<svg width="14" height="14" viewBox="0 0 14 14" fill="none"><path d="M9.5 2.5l2 2M2 10l.5-2.5 6-6 2 2-6 6L2 10z" stroke="currentColor" stroke-width="1.3" stroke-linecap="round" stroke-linejoin="round"/></svg>`;
        editBtn.onclick = () => startEditTodo(todo.id);
        actions.appendChild(editBtn);

        const completeBtn = document.createElement('button');
        completeBtn.className = 'btn-icon complete';
        completeBtn.title = 'Mark complete';
        completeBtn.innerHTML = `<svg width="14" height="14" viewBox="0 0 14 14" fill="none"><path d="M2 7.5L5 10.5L12 3.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/></svg>`;
        completeBtn.onclick = () => markComplete(todo.id);
        actions.appendChild(completeBtn);
      }

      const deleteBtn = document.createElement('button');
      deleteBtn.className = 'btn-icon';
      deleteBtn.title = 'Delete';
      deleteBtn.innerHTML = `<svg width="14" height="14" viewBox="0 0 14 14" fill="none"><path d="M2 3.5h10M5 3.5V2.5h4v1M5.5 6v4M8.5 6v4M3 3.5l.8 7.2a1 1 0 001 .8h4.4a1 1 0 001-.8L11 3.5" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/></svg>`;
      deleteBtn.onclick = () => deleteTodo(todo.id);
      actions.appendChild(deleteBtn);
    }

    list.appendChild(li);
  });
}

function startEditTodo(id) {
  editingTodoId = id;
  renderTodos(currentTodosCache);
}

function cancelEditTodo() {
  editingTodoId = null;
  renderTodos(currentTodosCache);
}

async function saveEditTodo(id) {
  const title       = document.getElementById(`edit-title-${id}`).value.trim();
  const description = document.getElementById(`edit-desc-${id}`).value.trim();
  const dueDate     = document.getElementById(`edit-due-${id}`).value;

  if (!title || !description || !dueDate) {
    showToast('Please fill in title, description, and due date.', 'error');
    return;
  }

  try {
    await apiRequest(`/todos/${id}`, {
      method: 'PUT',
      body: JSON.stringify({ title, description, dueDate }),
    });
    editingTodoId = null;
    showToast('Todo updated!', 'success');
    loadTodos();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function markComplete(id) {
  try {
    await apiRequest(`/todos/${id}/complete`, { method: 'PATCH' });
    showToast('Todo marked as complete! 🎉', 'success');
    loadTodos();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function deleteTodo(id) {
  try {
    await apiRequest(`/todos/${id}`, { method: 'DELETE' });
    showToast('Todo deleted.', 'info');
    loadTodos();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// ============================================================
// Short URL actions
// ============================================================

async function createShortUrl() {
  const originalUrl = document.getElementById('long-url').value.trim();

  if (!originalUrl) {
    showToast('Please enter a URL to shorten.', 'error');
    return;
  }

  if (!/^https?:\/\//.test(originalUrl)) {
    showToast('URL must start with http:// or https://', 'error');
    return;
  }

  const btn = document.getElementById('shorten-btn');
  const span = btn.querySelector('span');
  if (span) span.textContent = 'Shortening…';
  btn.disabled = true;

  try {
    await apiRequest(`/short-urls?userId=${currentUser.id}`, {
      method: 'POST',
      body: JSON.stringify({ originalUrl }),
    });
    document.getElementById('long-url').value = '';
    showToast('URL shortened!', 'success');
    loadShortUrls();
  } catch (err) {
    showToast(err.message, 'error');
  } finally {
    btn.disabled = false;
    if (span) span.textContent = 'Shorten URL';
  }
}

async function loadShortUrls() {
  try {
    const urls = await apiRequest(`/short-urls?userId=${currentUser.id}`);
    renderShortUrls(urls);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function renderShortUrls(urls) {
  const container = document.getElementById('short-url-list');
  container.innerHTML = '';

  if (!urls || !urls.length) {
    container.innerHTML = `<div class="empty-state"><div class="empty-icon">🔗</div><h3>No short URLs yet</h3><p>Shorten your first URL above!</p></div>`;
    return;
  }

  const sorted = [...urls].sort((a, b) => b.id - a.id);

  sorted.forEach(url => {
    const card = document.createElement('div');
    card.className = 'url-card';

    const createdDate = url.createdAt
      ? new Date(url.createdAt).toLocaleDateString('en-US', { year: 'numeric', month: 'short', day: 'numeric' })
      : '';

    card.innerHTML = `
      <div>
        <a href="${escapeHtml(url.shortUrl)}" target="_blank" class="url-short-link">${escapeHtml(url.shortUrl)}</a>
        <div class="url-original" title="${escapeHtml(url.originalUrl)}">→ ${escapeHtml(url.originalUrl)}</div>
        <div style="display:flex;gap:10px;margin-top:6px">
          <span style="font-size:12px;color:var(--color-text-3)">👆 ${url.clickCount || 0} clicks</span>
          ${createdDate ? `<span style="font-size:12px;color:var(--color-text-3)">📅 ${createdDate}</span>` : ''}
        </div>
      </div>
      <div style="display:flex;gap:8px;align-items:center;flex-shrink:0">
        <button class="url-copy-btn" onclick="copyToClipboard('${escapeHtml(url.shortUrl)}', this)">📋 Copy</button>
        <button class="btn-icon" title="Delete" onclick="deleteShortUrl(${url.id})">
          <svg width="14" height="14" viewBox="0 0 14 14" fill="none"><path d="M2 3.5h10M5 3.5V2.5h4v1M5.5 6v4M8.5 6v4M3 3.5l.8 7.2a1 1 0 001 .8h4.4a1 1 0 001-.8L11 3.5" stroke="currentColor" stroke-width="1.3" stroke-linecap="round"/></svg>
        </button>
      </div>
    `;

    container.appendChild(card);
  });
}

async function deleteShortUrl(id) {
  try {
    await apiRequest(`/short-urls/${id}`, { method: 'DELETE' });
    showToast('Short URL deleted.', 'info');
    loadShortUrls();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function copyToClipboard(text, btnEl) {
  navigator.clipboard.writeText(text).then(() => {
    const orig = btnEl.textContent;
    btnEl.textContent = '✅ Copied!';
    setTimeout(() => { btnEl.textContent = orig; }, 1500);
    showToast('Copied to clipboard!', 'success');
  }).catch(() => {
    showToast('Failed to copy. Please copy manually.', 'error');
  });
}

// ============================================================
// Admin Dashboard
// ============================================================

async function loadAdminDashboard() {
  try {
    const stats = await apiRequest('/admin/stats');
    document.getElementById('admin-stat-users').textContent     = stats.totalUsers;
    document.getElementById('admin-stat-todos').textContent     = stats.totalTodos;
    document.getElementById('admin-stat-completed').textContent = stats.completedTodos;
    document.getElementById('admin-stat-pending').textContent   = stats.pendingTodos;
  } catch (err) {
    showToast('Could not load admin stats: ' + err.message, 'error');
  }

  try {
    const users = await apiRequest('/admin/users');
    allAdminUsers = users;
    renderAdminUsers(users);
  } catch (err) {
    showToast('Could not load user list: ' + err.message, 'error');
  }
}

function filterAdminUsers() {
  const query = (document.getElementById('admin-user-search').value || '').toLowerCase();
  const filtered = allAdminUsers.filter(u =>
    u.name.toLowerCase().includes(query) ||
    u.emailId.toLowerCase().includes(query)
  );
  renderAdminUsers(filtered);
}

function renderAdminUsers(users) {
  const tbody    = document.getElementById('admin-users-tbody');
  const emptyEl  = document.getElementById('admin-empty');
  tbody.innerHTML = '';

  if (!users || !users.length) {
    emptyEl.classList.remove('hidden');
    return;
  }

  emptyEl.classList.add('hidden');

  users.forEach(user => {
    const isAdmin       = user.role === 'ROLE_ADMIN';
    const total         = user.totalTodos || 0;
    const completed     = user.completedTodos || 0;
    const pct           = total > 0 ? Math.round((completed / total) * 100) : 0;
    const roleClass     = isAdmin ? 'role-admin' : 'role-user';
    const roleLabel     = isAdmin ? '⭐ Admin' : 'User';

    const tr = document.createElement('tr');
    tr.innerHTML = `
      <td><span style="color:var(--color-text-3);font-weight:600">#${user.id}</span></td>
      <td><div class="admin-user-name">${escapeHtml(user.name)}</div></td>
      <td><div class="admin-user-email">${escapeHtml(user.emailId)}</div></td>
      <td><span style="color:var(--color-text-2);font-size:12px">${escapeHtml(user.mobileNumber || '—')}</span></td>
      <td><span class="role-pill ${roleClass}">${roleLabel}</span></td>
      <td>
        <div class="admin-task-mini">
          <span class="admin-task-counts">${completed}/${total} done</span>
        </div>
      </td>
      <td>
        <div style="display:flex;flex-direction:column;gap:3px">
          <div class="mini-progress"><div class="mini-progress-fill" style="width:${pct}%"></div></div>
          <span style="font-size:11px;color:var(--color-text-3)">${pct}%</span>
        </div>
      </td>
      <td>
        <div class="admin-actions">
          <button class="btn-admin btn-admin-view" onclick="viewUserTodos(${user.id}, '${escapeHtml(user.name)}')">View Todos</button>
          ${isAdmin
            ? `<button class="btn-admin btn-admin-demote" onclick="changeRole(${user.id}, 'ROLE_USER')">Demote</button>`
            : `<button class="btn-admin btn-admin-promote" onclick="changeRole(${user.id}, 'ROLE_ADMIN')">Promote</button>`
          }
          <button class="btn-admin btn-admin-delete" onclick="adminDeleteUser(${user.id}, '${escapeHtml(user.name)}')">Delete</button>
        </div>
      </td>
    `;
    tbody.appendChild(tr);
  });
}

async function viewUserTodos(userId, userName) {
  document.getElementById('modal-user-title').textContent = `${userName}'s Todos`;
  document.getElementById('modal-todos-list').innerHTML = '<p style="color:var(--color-text-2);text-align:center;padding:20px">Loading…</p>';
  document.getElementById('user-todos-modal').classList.remove('hidden');

  try {
    const todos = await apiRequest(`/admin/users/${userId}/todos`);
    const listEl = document.getElementById('modal-todos-list');
    listEl.innerHTML = '';

    if (!todos || !todos.length) {
      listEl.innerHTML = '<div class="empty-state"><div class="empty-icon">📋</div><h3>No todos found</h3></div>';
      return;
    }

    todos.forEach(todo => {
      const isCompleted = todo.status === 'COMPLETED';
      const div = document.createElement('div');
      div.className = 'modal-todo-item';
      div.innerHTML = `
        <div>
          <div class="modal-todo-title" style="${isCompleted ? 'text-decoration:line-through;opacity:0.6' : ''}">${escapeHtml(todo.title)}</div>
          <div class="modal-todo-due">📅 ${todo.dueDate} &nbsp;·&nbsp; ${escapeHtml(todo.description || '')}</div>
        </div>
        <span class="todo-status ${isCompleted ? 'status-completed' : 'status-pending'}" style="flex-shrink:0">${isCompleted ? 'Done' : 'Pending'}</span>
      `;
      listEl.appendChild(div);
    });
  } catch (err) {
    document.getElementById('modal-todos-list').innerHTML = `<p style="color:#f87171;text-align:center;padding:20px">${err.message}</p>`;
  }
}

function closeUserTodosModal(event) {
  if (event === null || event.target === document.getElementById('user-todos-modal')) {
    document.getElementById('user-todos-modal').classList.add('hidden');
  }
}

async function changeRole(userId, newRole) {
  const label = newRole === 'ROLE_ADMIN' ? 'promote to Admin' : 'demote to User';
  if (!confirm(`Are you sure you want to ${label} this user?`)) return;

  try {
    await apiRequest(`/admin/users/${userId}/role`, {
      method: 'PUT',
      body: JSON.stringify({ role: newRole }),
    });
    showToast(`User role updated to ${newRole === 'ROLE_ADMIN' ? 'Admin' : 'User'}.`, 'success');
    loadAdminDashboard();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

async function adminDeleteUser(userId, userName) {
  if (!confirm(`Delete user "${userName}" and all their todos? This cannot be undone.`)) return;

  try {
    await apiRequest(`/admin/users/${userId}`, { method: 'DELETE' });
    showToast(`User "${userName}" deleted.`, 'info');
    loadAdminDashboard();
  } catch (err) {
    showToast(err.message, 'error');
  }
}

// ============================================================
// Utilities
// ============================================================

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  const div = document.createElement('div');
  div.textContent = String(str);
  return div.innerHTML;
}

