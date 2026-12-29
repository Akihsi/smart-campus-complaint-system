/* Shared helpers: API calls, session handling, formatting. */
const Session = {
  save(data) { sessionStorage.setItem('session', JSON.stringify(data)); },
  get() { try { return JSON.parse(sessionStorage.getItem('session')); } catch (e) { return null; } },
  clear() { sessionStorage.removeItem('session'); }
};

async function api(path, options = {}) {
  const s = Session.get();
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (s && s.token) headers['Authorization'] = 'Bearer ' + s.token;
  const res = await fetch(path, { ...options, headers });
  if (res.status === 204) return null;
  let body = null;
  try { body = await res.json(); } catch (e) { /* no body */ }
  if (res.status === 401 && s) { Session.clear(); location.href = '/index.html'; }
  if (!res.ok) throw new Error((body && body.error) || 'Request failed (' + res.status + ')');
  return body;
}

function requireRole(role) {
  const s = Session.get();
  if (!s || s.role !== role) { location.href = '/index.html'; return null; }
  document.getElementById('who').textContent = s.displayName;
  return s;
}

async function logout() {
  try { await api('/api/auth/logout', { method: 'POST' }); } catch (e) { /* ignore */ }
  Session.clear();
  location.href = '/index.html';
}

function esc(t) {
  const d = document.createElement('div');
  d.textContent = t == null ? '' : String(t);
  return d.innerHTML;
}

function fmt(dt) { return dt ? new Date(dt).toLocaleString() : ''; }

function showMsg(el, text, ok) {
  el.className = 'msg ' + (ok ? 'ok' : 'err');
  el.textContent = text;
}

function clearMsg(el) { el.className = 'msg'; el.textContent = ''; }

async function fillSelect(select, url, anyLabel) {
  const items = await api(url);
  select.innerHTML = (anyLabel ? '<option value="">' + anyLabel + '</option>' : '') +
    items.map(i => '<option value="' + i.value + '">' + esc(i.label) + '</option>').join('');
}

/* Shows or hides a complaint's status timeline. */
async function toggleHistory(id, url) {
  const box = document.getElementById('h-' + id);
  if (box.innerHTML) { box.innerHTML = ''; return; }
  try {
    const items = await api(url);
    box.innerHTML = items.length
      ? '<ul class="timeline">' + items.map(h =>
          '<li><b>' + esc(h.statusLabel) + '</b> <span class="hint">' + fmt(h.changedAt) + '</span>' +
          (h.remarks ? '<div>' + esc(h.remarks) + '</div>' : '') + '</li>').join('') + '</ul>'
      : '<div class="hint">No history was recorded for this complaint.</div>';
  } catch (err) { box.innerHTML = '<div class="msg err">' + esc(err.message) + '</div>'; }
}

/* ---- Look and feel: icons, greeting, category grid ---- */
function svg(paths) {
  return '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + paths + '</svg>';
}

const ICONS = {
  CLASSROOM_INFRASTRUCTURE: svg('<rect x="3" y="4" width="18" height="12" rx="2"/><path d="M8 20l4-4 4 4M7 9h6M7 12h3"/>'),
  ELECTRICITY_WATER: svg('<path d="M13 2L4 14h6l-1 8 9-12h-6z"/>'),
  CLEANLINESS_MAINTENANCE: svg('<path d="M15 4a5 5 0 0 0-5 6.5L3.5 17a2.1 2.1 0 0 0 3 3l6.5-6.5A5 5 0 0 0 20 8l-3 3-3-1-1-3z"/>'),
  WIFI_CONNECTIVITY: svg('<path d="M2 8.5a15 15 0 0 1 20 0M5.5 12.5a10 10 0 0 1 13 0M9 16a5 5 0 0 1 6 0"/><circle cx="12" cy="19.5" r="1"/>'),
  CAMPUS_FACILITIES: svg('<path d="M3 21h18M5 21V8l7-5 7 5v13M10 21v-5h4v5M9 11h.01M15 11h.01"/>')
};

function greet() {
  const h = new Date().getHours();
  document.getElementById('hello').textContent =
    h < 12 ? 'Good morning' : h < 17 ? 'Good afternoon' : 'Good evening';
  document.getElementById('name').textContent = Session.get().displayName;
}

/* Draws one button per category and calls onPick(value) when pressed. */
async function categoryGrid(box, onPick) {
  const items = await api('/api/meta/categories');
  box.innerHTML = items.map(i =>
    '<button type="button" class="icon" data-v="' + i.value + '">' + (ICONS[i.value] || '') + '<span>' + esc(i.label) + '</span></button>').join('');
  box.onclick = e => {
    const b = e.target.closest('button');
    if (b) onPick(b.dataset.v);
  };
}

function markSelected(selector, value) {
  document.querySelectorAll(selector).forEach(b => {
    b.classList.toggle('on', b.dataset.v === value);
    b.setAttribute('aria-pressed', b.dataset.v === value);
  });
}
