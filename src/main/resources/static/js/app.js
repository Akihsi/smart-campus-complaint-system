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
