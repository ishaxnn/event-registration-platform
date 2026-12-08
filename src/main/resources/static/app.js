(() => {
  const $ = (selector, root = document) => root.querySelector(selector);
  const $$ = (selector, root = document) => [...root.querySelectorAll(selector)];
  const state = { events: [], filter: 'all', search: '', authMode: 'login', token: localStorage.getItem('gather.token'), claims: null, toastTimer: null, qrUrls: new Set() };

  function escapeHtml(value = '') {
    return String(value).replace(/[&<>"']/g, (character) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[character]);
  }

  function tokenClaims(token) {
    try {
      const part = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      return JSON.parse(decodeURIComponent(atob(part).split('').map((character) => `%${character.charCodeAt(0).toString(16).padStart(2, '0')}`).join('')));
    } catch { return null; }
  }

  async function api(path, options = {}) {
    const headers = new Headers(options.headers || {});
    if (state.token) headers.set('Authorization', `Bearer ${state.token}`);
    if (options.body && !(options.body instanceof FormData)) headers.set('Content-Type', 'application/json');
    const response = await fetch(path, { ...options, headers });
    if (response.status === 204) return null;
    const contentType = response.headers.get('content-type') || '';
    const body = contentType.includes('application/json') ? await response.json() : await response.text();
    if (!response.ok) {
      const message = typeof body === 'object' ? body.detail || body.message || body.title : body;
      throw new Error(message || `The request didn’t work (${response.status}).`);
    }
    return body;
  }

  function toast(message) {
    const element = $('#toast');
    element.textContent = message;
    element.classList.add('show');
    clearTimeout(state.toastTimer);
    state.toastTimer = setTimeout(() => element.classList.remove('show'), 3400);
  }

  function dateParts(value) {
    const date = new Date(value);
    return { date, month: new Intl.DateTimeFormat('en', { month: 'short' }).format(date), day: new Intl.DateTimeFormat('en', { day: '2-digit' }).format(date), weekday: new Intl.DateTimeFormat('en', { weekday: 'short' }).format(date), time: new Intl.DateTimeFormat('en', { hour: 'numeric', minute: '2-digit' }).format(date) };
  }

  function categoryFor(event) {
    const words = `${event.title} ${event.description || ''}`.toLowerCase();
    if (/workshop|class|learn|build|paint|cook|craft|hands.on/.test(words)) return { label: 'WORKSHOP', key: 'workshop', theme: 'workshop' };
    if (/meetup|social|coffee|dinner|club|community|hang|network|together/.test(words)) return { label: 'GOOD COMPANY', key: 'social', theme: 'social' };
    if (/talk|lecture|panel|speaker|ideas|conference|story|conversation|tech|design/.test(words)) return { label: 'TALKS & IDEAS', key: 'talk', theme: 'talk' };
    const themes = ['night', 'warm', 'talk', 'workshop', 'social'];
    const seed = [...event.title].reduce((total, character) => total + character.charCodeAt(0), 0);
    return { label: 'ON THE CALENDAR', key: 'other', theme: themes[seed % themes.length] };
  }

  function renderEvents() {
    const query = state.search.trim().toLowerCase();
    const visible = state.events.filter((event) => {
      const category = categoryFor(event);
      const matchesCategory = state.filter === 'all' || category.key === state.filter;
      const haystack = `${event.title} ${event.description || ''} ${event.location}`.toLowerCase();
      return matchesCategory && haystack.includes(query);
    });
    $('#event-grid').innerHTML = visible.map((event) => {
      const date = dateParts(event.startsAt);
      const category = categoryFor(event);
      const remaining = event.availableSeats ?? Math.max(0, event.capacity - event.registeredCount);
      const full = remaining < 1;
      const accent = category.theme === 'talk' ? '#d58c69' : category.theme === 'workshop' ? '#e6cd75' : category.theme === 'social' ? '#d98061' : '#d8bd70';
      return `<article class="event-card">
        <div class="event-visual theme-${category.theme}" style="--visual-accent:${accent}">
          <div class="event-date"><strong>${date.day}</strong><span>${date.month}</span></div><div class="visual-orbit"></div><div class="visual-disc"></div><div class="visual-shape"></div><span class="visual-flower" aria-hidden="true">✳</span><span class="visual-label">GATHER / ${String(event.id).padStart(2, '0')}</span>
        </div>
        <div class="event-content"><div class="event-meta"><span class="event-category">${category.label}</span><span>${date.weekday} · ${date.time}</span></div><h3>${escapeHtml(event.title)}</h3><p class="event-description">${escapeHtml(event.description || 'A good reason to get out and meet someone new.')}</p><div class="event-bottom"><span class="event-location">⌖ &nbsp;${escapeHtml(event.location)} · ${full ? 'Waitlist open' : `${remaining} ${remaining === 1 ? 'seat' : 'seats'} left`}</span><button class="event-action" data-register="${event.id}" type="button">${full ? 'Join waitlist' : 'I’m in'} <span>↗</span></button></div></div>
      </article>`;
    }).join('');
    $('#empty-state').hidden = state.events.length > 0;
    $('#no-results').hidden = state.events.length === 0 || visible.length > 0;
    $('#event-count').textContent = state.events.length ? `${state.events.length} ${state.events.length === 1 ? 'good plan' : 'good plans'} coming up` : 'A few good plans, coming up';
  }

  async function loadEvents() {
    const banner = $('#status-banner');
    banner.hidden = true;
    try {
      const events = await api('/api/events');
      state.events = Array.isArray(events) ? events.filter((event) => new Date(event.startsAt).getTime() > Date.now()) : [];
      renderEvents();
    } catch (error) {
      state.events = [];
      renderEvents();
      banner.textContent = 'We couldn’t reach the events right now. Give it a moment and try again.';
      banner.hidden = false;
    }
  }

  function showAuth(mode = 'login') {
    state.authMode = mode;
    updateAuthMode();
    $('#auth-message').textContent = '';
    $('#auth-message').className = 'form-message';
    $('#auth-modal').showModal();
  }

  function updateAuthMode() {
    const registering = state.authMode === 'register';
    $$('.auth-tab').forEach((tab) => {
      const selected = tab.dataset.mode === state.authMode;
      tab.classList.toggle('active', selected);
      tab.setAttribute('aria-selected', String(selected));
    });
    $('#name-field').hidden = !registering;
    $('#name-field input').required = registering;
    $('#auth-title').innerHTML = registering ? 'Make yourself <em>at home.</em>' : 'Come on <em>in.</em>';
    $('#auth-intro').textContent = registering ? 'One small step between you and a room full of possibilities.' : 'Your people are out there. Let’s find them.';
    $('#auth-submit').innerHTML = `${registering ? 'Create my account' : 'Log in'} <span aria-hidden="true">↗</span>`;
    $('#auth-form [name="password"]').autocomplete = registering ? 'new-password' : 'current-password';
  }

  function updateHeader() {
    const host = $('#header-actions');
    if (state.token && state.claims) {
      const shortName = state.claims.name || state.claims.sub?.split('@')[0] || 'You';
      host.innerHTML = `<span class="header-greeting">Hey, ${escapeHtml(shortName)}</span><button class="button button-dark button-small" id="signup-open" type="button">Your plans <span aria-hidden="true">↗</span></button>`;
      $('#signup-open').addEventListener('click', openTickets);
    } else {
      host.innerHTML = '<button class="text-button" id="login-open" type="button">Log in</button><button class="button button-dark button-small" id="signup-open" type="button">Join Gather <span aria-hidden="true">↗</span></button>';
      $('#login-open').addEventListener('click', () => showAuth('login'));
      $('#signup-open').addEventListener('click', () => showAuth('register'));
    }
  }

  async function openTickets() {
    if (!state.token) return showAuth('login');
    await loadTickets();
    $('#tickets-modal').showModal();
  }

  async function loadTickets() {
    const list = $('#ticket-list');
    list.innerHTML = '<p class="modal-intro">Getting your plans together…</p>';
    $('#admin-area').hidden = state.claims?.role !== 'ADMIN';
    try {
      const registrations = await api('/api/me/registrations');
      if (!registrations.length) {
        list.innerHTML = '<div class="empty-state"><span class="empty-flower">✳</span><h3>Nothing on your calendar. Yet.</h3><p>Find a room that feels like yours and make a plan.</p></div>';
      } else {
        list.innerHTML = registrations.map((registration) => {
          const date = dateParts(registration.startsAt);
          const status = registration.status.toLowerCase();
          const canCancel = registration.status !== 'CANCELLED';
          return `<article class="ticket-row"><div class="ticket-date"><strong>${date.day}</strong><span>${date.month}</span></div><div class="ticket-info"><strong>${escapeHtml(registration.eventTitle)}</strong><span>${date.weekday} · ${date.time} · registration #${registration.registrationId}</span><div class="ticket-controls">${registration.ticketCode ? `<span class="ticket-code">Ticket ${escapeHtml(registration.ticketCode.slice(0, 8))}…</span><button class="text-button qr-toggle" type="button" data-qr="${escapeHtml(registration.ticketCode)}">Show ticket QR</button>` : registration.waitlistPosition ? `<span class="ticket-code">Waitlist position ${registration.waitlistPosition}</span>` : ''}</div><div class="ticket-qr" id="qr-${escapeHtml(registration.ticketCode || '')}"></div></div><div class="ticket-side"><span class="ticket-state ${status}">${escapeHtml(registration.status)}</span>${canCancel ? `<button class="text-button cancel-registration" type="button" data-cancel="${registration.registrationId}">Cancel</button>` : ''}</div></article>`;
        }).join('');
      }
      if (state.claims?.role === 'ADMIN') await loadAnalytics();
    } catch (error) {
      list.innerHTML = `<div class="status-banner">${escapeHtml(error.message)}</div>`;
    }
  }

  async function loadAnalytics() {
    const stats = await api('/api/admin/analytics');
    const items = [['Events', stats.eventCount], ['Registrations', stats.registrationCount], ['Confirmed', stats.confirmedCount], ['Waiting', stats.waitlistedCount]];
    $('#stats-grid').innerHTML = items.map(([label, value]) => `<div class="stat-card"><strong>${Number(value) || 0}</strong><span>${label}</span></div>`).join('');
  }

  async function toggleQr(button) {
    const code = button.dataset.qr;
    const container = $(`#qr-${CSS.escape(code)}`);
    if (container.classList.contains('visible')) {
      container.classList.remove('visible');
      button.textContent = 'Show ticket QR';
      return;
    }
    try {
      const response = await fetch(`/api/tickets/${encodeURIComponent(code)}/qr`, { headers: { Authorization: `Bearer ${state.token}` } });
      if (!response.ok) throw new Error('Ticket QR could not be loaded.');
      const url = URL.createObjectURL(await response.blob());
      state.qrUrls.add(url);
      container.innerHTML = `<img src="${url}" alt="QR code for ticket ${escapeHtml(code)}">`;
      container.classList.add('visible');
      button.textContent = 'Hide ticket QR';
    } catch (error) { toast(error.message); }
  }

  async function authenticate(form) {
    const data = new FormData(form);
    const message = $('#auth-message');
    const submit = $('#auth-submit');
    submit.disabled = true;
    submit.textContent = state.authMode === 'register' ? 'Making room for you…' : 'One moment…';
    message.textContent = '';
    try {
      if (state.authMode === 'register') {
        await api('/api/auth/register', { method: 'POST', body: JSON.stringify({ fullName: data.get('fullName'), email: data.get('email'), password: data.get('password') }) });
      }
      const result = await api('/api/auth/login', { method: 'POST', body: JSON.stringify({ email: data.get('email'), password: data.get('password') }) });
      state.token = result.accessToken;
      localStorage.setItem('gather.token', state.token);
      state.claims = tokenClaims(state.token);
      updateHeader();
      $('#auth-modal').close();
      form.reset();
      toast(state.authMode === 'register' ? 'You’re in. Welcome to Gather.' : 'Good to see you again.');
      if (state.pendingEventId) {
        const eventId = state.pendingEventId;
        state.pendingEventId = null;
        await registerForEvent(eventId);
      }
    } catch (error) {
      message.textContent = error.message;
    } finally {
      submit.disabled = false;
      updateAuthMode();
    }
  }

  async function registerForEvent(eventId) {
    if (!state.token) { state.pendingEventId = eventId; return showAuth('login'); }
    try {
      const result = await api(`/api/events/${eventId}/registrations`, { method: 'POST' });
      toast(result.status === 'CONFIRMED' ? 'You’re on the list. See you there.' : `You’re on the waitlist${result.waitlistPosition ? ` at #${result.waitlistPosition}` : ''}.`);
      await loadEvents();
      await openTickets();
    } catch (error) { toast(error.message); }
  }

  function localDateTimeToOffset(value) {
    const date = new Date(value);
    const offset = -date.getTimezoneOffset();
    const sign = offset >= 0 ? '+' : '-';
    const hours = String(Math.floor(Math.abs(offset) / 60)).padStart(2, '0');
    const minutes = String(Math.abs(offset) % 60).padStart(2, '0');
    return `${value}:00${sign}${hours}:${minutes}`;
  }

  async function createEvent(form) {
    const data = new FormData(form);
    const message = $('#event-message');
    const button = form.querySelector('button[type="submit"]');
    button.disabled = true;
    message.textContent = '';
    try {
      await api('/api/events', { method: 'POST', body: JSON.stringify({ title: data.get('title'), description: data.get('description'), location: data.get('location'), startsAt: localDateTimeToOffset(data.get('startsAt')), capacity: Number(data.get('capacity')) }) });
      message.className = 'form-message success full-field';
      message.textContent = 'It’s on the calendar. The listing is live.';
      form.reset();
      await loadEvents();
      await loadAnalytics();
    } catch (error) { message.className = 'form-message full-field'; message.textContent = error.message; }
    finally { button.disabled = false; }
  }

  async function cancelRegistration(id) {
    if (!window.confirm('Cancel this registration? If you have a confirmed seat, it may go to the next person on the waitlist.')) return;
    try {
      await api(`/api/registrations/${id}`, { method: 'DELETE' });
      toast('Registration cancelled. The next person has been notified if a seat opened.');
      await loadTickets();
      await loadEvents();
    } catch (error) { toast(error.message); }
  }

  function setFilter(button) {
    state.filter = button.dataset.filter;
    $$('.filter-chip').forEach((chip) => chip.classList.toggle('selected', chip === button));
    renderEvents();
  }

  function restoreSession() {
    state.claims = state.token ? tokenClaims(state.token) : null;
    if (!state.claims || state.claims.exp <= Math.floor(Date.now() / 1000)) {
      state.token = null;
      state.claims = null;
      localStorage.removeItem('gather.token');
    }
    updateHeader();
  }

  $('#login-open').addEventListener('click', () => showAuth('login'));
  $('#signup-open').addEventListener('click', () => showAuth('register'));
  $('#tickets-nav').addEventListener('click', openTickets);
  $$('.auth-tab').forEach((tab) => tab.addEventListener('click', () => { state.authMode = tab.dataset.mode; updateAuthMode(); $('#auth-message').textContent = ''; }));
  $('#auth-form').addEventListener('submit', (event) => { event.preventDefault(); authenticate(event.currentTarget); });
  $$('.filter-chip').forEach((button) => button.addEventListener('click', () => setFilter(button)));
  $('#event-search').addEventListener('input', (event) => { state.search = event.target.value; renderEvents(); });
  $('#clear-filters').addEventListener('click', () => { state.search = ''; state.filter = 'all'; $('#event-search').value = ''; $$('.filter-chip').forEach((chip) => chip.classList.toggle('selected', chip.dataset.filter === 'all')); renderEvents(); });
  $('#event-grid').addEventListener('click', (event) => { const button = event.target.closest('[data-register]'); if (button) registerForEvent(button.dataset.register); });
  $('#ticket-list').addEventListener('click', (event) => {
    const qrButton = event.target.closest('[data-qr]');
    const cancelButton = event.target.closest('[data-cancel]');
    if (qrButton) toggleQr(qrButton);
    if (cancelButton) cancelRegistration(cancelButton.dataset.cancel);
  });
  $('#event-form').addEventListener('submit', (event) => { event.preventDefault(); createEvent(event.currentTarget); });
  $('#platform-stats').addEventListener('click', async (event) => { const button = event.currentTarget; button.disabled = true; try { await loadAnalytics(); toast('Numbers are up to date.'); } catch (error) { toast(error.message); } finally { button.disabled = false; } });
  $('#logout-button').addEventListener('click', () => {
    state.qrUrls.forEach(URL.revokeObjectURL);
    state.qrUrls.clear();
    state.token = null;
    state.claims = null;
    localStorage.removeItem('gather.token');
    updateHeader();
    $('#tickets-modal').close();
    toast('You’re logged out. See you around.');
  });
  $('#mobile-menu').addEventListener('click', (event) => {
    const expanded = event.currentTarget.getAttribute('aria-expanded') === 'true';
    event.currentTarget.setAttribute('aria-expanded', String(!expanded));
    event.currentTarget.setAttribute('aria-label', expanded ? 'Open menu' : 'Close menu');
    $('.topbar').classList.toggle('mobile-open', !expanded);
  });
  $('#tickets-nav').addEventListener('click', () => $('.topbar').classList.remove('mobile-open'));
  $('#auth-modal').addEventListener('click', (event) => { if (event.target === event.currentTarget) event.currentTarget.close(); });
  $('#tickets-modal').addEventListener('click', (event) => { if (event.target === event.currentTarget) event.currentTarget.close(); });
  restoreSession();
  updateAuthMode();
  loadEvents();
})();
