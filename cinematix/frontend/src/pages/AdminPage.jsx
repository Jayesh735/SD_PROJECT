import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { useApp } from '../context/AppContext';
import './AdminPage.css';

// ─── Direct API calls (bypass interceptor issues) ───────────────────────────
const BASE = 'http://localhost:8080/api/admin';

async function apiFetch(path, method = 'GET', body = null) {
  const opts = {
    method,
    headers: { 'Content-Type': 'application/json' },
  };
  if (body) opts.body = JSON.stringify(body);
  const res = await fetch(BASE + path, opts);
  const json = await res.json();
  if (!res.ok) throw new Error(json.message || 'Request failed');
  return json.data;
}

// Strip empty strings so backend doesn't try to parse "" as a number
function cleanForm(form) {
  const clean = {};
  for (const [k, v] of Object.entries(form)) {
    if (v === '' || v === null || v === undefined) continue;
    clean[k] = v;
  }
  return clean;
}

const A = {
  getDashboard: ()           => apiFetch('/dashboard'),
  getMovies:    ()           => apiFetch('/movies'),
  createMovie:  (d)          => apiFetch('/movies', 'POST', d),
  updateMovie:  (id, d)      => apiFetch(`/movies/${id}`, 'PUT', d),
  deleteMovie:  (id)         => apiFetch(`/movies/${id}`, 'DELETE'),
  getTheatres:  ()           => apiFetch('/theatres'),
  createTheatre:(d)          => apiFetch('/theatres', 'POST', d),
  updateTheatre:(id,d)       => apiFetch(`/theatres/${id}`, 'PUT', d),
  deleteTheatre:(id)         => apiFetch(`/theatres/${id}`, 'DELETE'),
  getScreens:   ()           => apiFetch('/screens'),
  createScreen: (d)          => apiFetch('/screens', 'POST', d),
  deleteScreen: (id)         => apiFetch(`/screens/${id}`, 'DELETE'),
  getShows:     ()           => apiFetch('/shows'),
  createShow:   (d)          => apiFetch('/shows', 'POST', d),
  updateShowStatus:(id,s)    => apiFetch(`/shows/${id}/status`, 'PUT', { status: s }),
  deleteShow:   (id)         => apiFetch(`/shows/${id}`, 'DELETE'),
  getUsers:     ()           => apiFetch('/users'),
  createUser:   (d)          => apiFetch('/users', 'POST', d),
  updateUser:   (id, d)      => apiFetch(`/users/${id}`, 'PUT', d),
  updateUserRole:(id,r)      => apiFetch(`/users/${id}/role`, 'PUT', { role: r }),
  deleteUser:   (id)         => apiFetch(`/users/${id}`, 'DELETE'),
  getBookings:  ()           => apiFetch('/bookings'),
};


// Normalize movie object from API for form use
// Java LocalDate serializes as [year,month,day] if Jackson not configured - handle both
function normalizeMovie(m) {
  if (!m) return { title:'', description:'', genre:'', language:'Hindi', durationMinutes:'', posterUrl:'', trailerUrl:'', imdbScore:'', releaseDate:'', status:'NOW_SHOWING' };
  
  let releaseDate = m.releaseDate || '';
  // Handle Java array format [2024, 1, 15]
  if (Array.isArray(releaseDate)) {
    const [y, mo, d] = releaseDate;
    releaseDate = `${y}-${String(mo).padStart(2,'0')}-${String(d).padStart(2,'0')}`;
  }
  
  return {
    ...m,
    releaseDate,
    durationMinutes: m.durationMinutes ?? '',
    imdbScore: m.imdbScore ?? '',
    posterUrl: m.posterUrl || '',
    trailerUrl: m.trailerUrl || '',
    description: m.description || '',
    genre: m.genre || '',
    language: m.language || 'Hindi',
    status: m.status || 'NOW_SHOWING',
  };
}

// Normalize show object for form use
function normalizeShow(s) {
  if (!s) return {};
  let showDate = s.showDate || '';
  let startTime = s.startTime || '';
  let endTime = s.endTime || '';
  
  if (Array.isArray(showDate)) {
    const [y,mo,d] = showDate;
    showDate = `${y}-${String(mo).padStart(2,'0')}-${String(d).padStart(2,'0')}`;
  }
  if (Array.isArray(startTime)) {
    const [h,min] = startTime;
    startTime = `${String(h).padStart(2,'0')}:${String(min).padStart(2,'0')}`;
  }
  if (Array.isArray(endTime)) {
    const [h,min] = endTime;
    endTime = `${String(h).padStart(2,'0')}:${String(min).padStart(2,'0')}`;
  }
  // Handle string format "HH:MM:SS" -> "HH:MM"
  if (typeof startTime === 'string' && startTime.length > 5) startTime = startTime.substring(0,5);
  if (typeof endTime === 'string' && endTime.length > 5) endTime = endTime.substring(0,5);
  
  return { ...s, showDate, startTime, endTime };
}

// ─── Main Component ──────────────────────────────────────────────────────────
export default function AdminPage() {
  const { user, addToast } = useApp();
  const navigate = useNavigate();
  const [tab, setTab] = useState('dashboard');

  useEffect(() => {
    if (!user) { navigate('/login'); return; }
    if (user.role !== 'ADMIN') { navigate('/'); return; }
  }, [user, navigate]);

  if (!user || user.role !== 'ADMIN') return null;

  const tabs = [
    { id: 'dashboard', icon: '◈', label: 'Dashboard' },
    { id: 'movies',    icon: '🎬', label: 'Movies'    },
    { id: 'shows',     icon: '🕐', label: 'Shows'     },
    { id: 'theatres',  icon: '🏛',  label: 'Theatres'  },
    { id: 'screens',   icon: '📺', label: 'Screens'   },
    { id: 'users',     icon: '👥', label: 'Users'     },
    { id: 'bookings',  icon: '🎟',  label: 'Bookings'  },
  ];

  return (
    <div className="ap-wrap">
      {/* Sidebar */}
      <aside className="ap-sidebar">
        <div className="ap-brand">
          <span>🎬</span>
          <div>
            <div className="ap-brand-name">MovieTicket</div>
            <div className="ap-brand-role">Admin Panel</div>
          </div>
        </div>

        <nav className="ap-nav">
          {tabs.map(t => (
            <button key={t.id} onClick={() => setTab(t.id)}
              className={`ap-navbtn ${tab === t.id ? 'active' : ''}`}>
              <span className="ap-navicon">{t.icon}</span>
              {t.label}
            </button>
          ))}
        </nav>

        <div className="ap-sidebar-footer">
          <div className="ap-user-info">
            <div className="ap-avatar">{user.name[0].toUpperCase()}</div>
            <div>
              <div className="ap-uname">{user.name}</div>
              <div className="ap-urole">Administrator</div>
            </div>
          </div>
          <button className="ap-back-btn" onClick={() => navigate('/')}>← Back to site</button>
        </div>
      </aside>

      {/* Content */}
      <main className="ap-main">
        {tab === 'dashboard' && <Dashboard toast={addToast} />}
        {tab === 'movies'    && <Movies    toast={addToast} />}
        {tab === 'shows'     && <Shows     toast={addToast} />}
        {tab === 'theatres'  && <Theatres  toast={addToast} />}
        {tab === 'screens'   && <Screens   toast={addToast} />}
        {tab === 'users'     && <Users     toast={addToast} />}
        {tab === 'bookings'  && <Bookings  toast={addToast} />}
      </main>
    </div>
  );
}

// ─── useData hook ────────────────────────────────────────────────────────────
function useData(fetcher) {
  const [data, setData] = useState([]);
  const [loading, setLoading] = useState(true);

  const reload = () => {
    setLoading(true);
    fetcher().then(d => { setData(d || []); setLoading(false); })
             .catch(() => setLoading(false));
  };

  useEffect(() => { reload(); }, []);
  return { data, loading, reload, setData };
}

// ─── Shared UI primitives ────────────────────────────────────────────────────
function PageHeader({ title, btnLabel, onAdd }) {
  return (
    <div className="ap-page-header">
      <h2 className="ap-page-title">{title}</h2>
      {btnLabel && <button className="btn btn-primary" onClick={onAdd}>{btnLabel}</button>}
    </div>
  );
}

function Tbl({ cols, rows, empty }) {
  if (!rows.length) return <div className="ap-empty">{empty || 'No data yet.'}</div>;
  return (
    <div className="ap-table-wrap">
      <table className="ap-table">
        <thead><tr>{cols.map(c => <th key={c}>{c}</th>)}</tr></thead>
        <tbody>{rows}</tbody>
      </table>
    </div>
  );
}

function EditBtn({ onClick }) {
  return <button className="ap-edit-btn" onClick={onClick}>Edit</button>;
}
function DelBtn({ onClick }) {
  return <button className="ap-del-btn" onClick={onClick}>Delete</button>;
}

function Badge({ val, map }) {
  const [cls, txt] = (map && map[val]) || ['badge-muted', val];
  return <span className={`badge ${cls}`} style={{ fontSize: '0.65rem' }}>{txt}</span>;
}

// ─── Modal ───────────────────────────────────────────────────────────────────
function Modal({ title, onClose, onSave, saving, children }) {
  return (
    <div className="ap-modal-overlay" onClick={onClose}>
      <div className="ap-modal" onClick={e => e.stopPropagation()}>
        <div className="ap-modal-header">
          <h3>{title}</h3>
          <button className="ap-modal-close" onClick={onClose}>✕</button>
        </div>
        <div className="ap-modal-body">{children}</div>
        <div className="ap-modal-footer">
          <button className="btn btn-ghost" onClick={onClose}>Cancel</button>
          <button className="btn btn-primary" onClick={onSave} disabled={saving}>
            {saving ? 'Saving…' : 'Save'}
          </button>
        </div>
      </div>
    </div>
  );
}

function FG({ label, children }) {
  return (
    <div className="ap-fg">
      <label className="ap-flabel">{label}</label>
      {children}
    </div>
  );
}

// ─── DASHBOARD ───────────────────────────────────────────────────────────────
function Dashboard({ toast }) {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    A.getDashboard()
      .then(d => { setStats(d); setLoading(false); })
      .catch(e => { toast('Load failed: ' + e.message, 'error'); setLoading(false); });
  }, []);

  if (loading) return <Spinner />;

  const cards = [
    { label: 'Movies',    val: stats?.totalMovies,     icon: '🎬' },
    { label: 'Theatres',  val: stats?.totalTheatres,   icon: '🏛'  },
    { label: 'Bookings',  val: stats?.totalBookings,   icon: '🎟'  },
    { label: 'Users',     val: stats?.totalUsers,      icon: '👥'  },
    { label: 'Revenue',   val: '₹' + Math.round(stats?.totalRevenue || 0).toLocaleString('en-IN'), icon: '💰' },
    { label: 'Confirmed', val: stats?.confirmedBookings, icon: '✅' },
    { label: 'Cancelled', val: stats?.cancelledBookings, icon: '❌' },
  ];

  return (
    <div className="ap-content">
      <PageHeader title="Dashboard" />
      <div className="ap-stat-grid">
        {cards.map(c => (
          <div key={c.label} className="ap-stat-card">
            <div className="ap-stat-icon">{c.icon}</div>
            <div className="ap-stat-val">{c.val ?? 0}</div>
            <div className="ap-stat-lbl">{c.label}</div>
          </div>
        ))}
      </div>
    </div>
  );
}

// ─── MOVIES ──────────────────────────────────────────────────────────────────
function Movies({ toast }) {
  const { data: movies, loading, reload } = useData(A.getMovies);
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [saving, setSaving] = useState(false);

  const open = (movie = null) => {
    setForm(normalizeMovie(movie));
    setModal(movie ? 'edit' : 'add');
  };

  const save = async () => {
    if (!form.title?.trim()) { toast('Title is required', 'warning'); return; }
    setSaving(true);
    const clean = cleanForm(form);
    try {
      if (modal === 'edit') await A.updateMovie(form.id, clean);
      else                  await A.createMovie(clean);
      toast(`Movie ${modal === 'edit' ? 'updated' : 'created'}!`, 'success');
      setModal(null); reload();
    } catch (e) { toast('Error: ' + e.message, 'error'); }
    setSaving(false);
  };

  const del = async (m) => {
    if (!window.confirm(`Delete "${m.title}"?`)) return;
    try { await A.deleteMovie(m.id); toast('Movie deleted!', 'success'); reload(); }
    catch (e) { toast('Delete failed: ' + e.message, 'error'); }
  };

  const statusMap = { NOW_SHOWING: ['badge-teal','Now Showing'], UPCOMING: ['badge-gold','Upcoming'], ENDED: ['badge-muted','Ended'] };
  const sf = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="ap-content">
      <PageHeader title="Movies" btnLabel="+ Add Movie" onAdd={() => open()} />
      {loading ? <Spinner /> : (
        <Tbl
          cols={['Title','Genre','Language','Duration','IMDB','Status','Actions']}
          empty="No movies yet. Click + Add Movie to create one."
          rows={movies.map(m => (
            <tr key={m.id}>
              <td className="ap-td-name">{m.title}</td>
              <td className="ap-td-sec">{m.genre}</td>
              <td>{m.language}</td>
              <td>{m.durationMinutes} min</td>
              <td>⭐ {m.imdbScore || '—'}</td>
              <td><Badge val={m.status} map={statusMap} /></td>
              <td><span className="ap-acts"><EditBtn onClick={() => open(m)} /><DelBtn onClick={() => del(m)} /></span></td>
            </tr>
          ))}
        />
      )}

      {modal && (
        <Modal title={modal === 'edit' ? 'Edit Movie' : 'Add Movie'} onClose={() => setModal(null)} onSave={save} saving={saving}>
          <div className="ap-form-grid">
            <FG label="Title *"><input value={form.title||''} onChange={e => sf('title',e.target.value)} placeholder="Movie title" /></FG>
            <FG label="Genre"><input value={form.genre||''} onChange={e => sf('genre',e.target.value)} placeholder="e.g. Action, Drama" /></FG>
            <FG label="Language"><input value={form.language||''} onChange={e => sf('language',e.target.value)} placeholder="Hindi" /></FG>
            <FG label="Duration (min)"><input type="number" value={form.durationMinutes||''} onChange={e => sf('durationMinutes',e.target.value)} /></FG>
            <FG label="IMDB Score"><input type="number" step="0.1" min="0" max="10" value={form.imdbScore||''} onChange={e => sf('imdbScore',e.target.value)} /></FG>
            <FG label="Release Date"><input type="date" value={form.releaseDate||''} onChange={e => sf('releaseDate',e.target.value)} /></FG>
            <FG label="Status">
              <select value={form.status||'NOW_SHOWING'} onChange={e => sf('status',e.target.value)}>
                <option value="NOW_SHOWING">Now Showing</option>
                <option value="UPCOMING">Upcoming</option>
                <option value="ENDED">Ended</option>
              </select>
            </FG>
            <FG label="Poster URL"><input value={form.posterUrl||''} onChange={e => sf('posterUrl',e.target.value)} placeholder="https://..." /></FG>
            <div className="ap-fg ap-full"><label className="ap-flabel">Description</label>
              <textarea rows={3} value={form.description||''} onChange={e => sf('description',e.target.value)} placeholder="Movie synopsis" />
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── THEATRES ─────────────────────────────────────────────────────────────────
function Theatres({ toast }) {
  const { data: theatres, loading, reload } = useData(A.getTheatres);
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [saving, setSaving] = useState(false);

  const open = (t = null) => {
    setForm(t ? {
      ...t,
      totalScreens: t.totalScreens ?? '',
      address: t.address || '',
      city: t.city || '',
      state: t.state || '',
      pincode: t.pincode || '',
    } : { name:'', address:'', city:'', state:'', pincode:'', totalScreens:'' });
    setModal(t ? 'edit' : 'add');
  };

  const save = async () => {
    if (!form.name?.trim()) { toast('Name is required', 'warning'); return; }
    setSaving(true);
    try {
      const tc = cleanForm(form);
      if (modal === 'edit') await A.updateTheatre(form.id, tc);
      else                  await A.createTheatre(tc);
      toast(`Theatre ${modal === 'edit' ? 'updated' : 'created'}!`, 'success');
      setModal(null); reload();
    } catch (e) { toast('Error: ' + e.message, 'error'); }
    setSaving(false);
  };

  const del = async (t) => {
    if (!window.confirm(`Delete "${t.name}"?`)) return;
    try { await A.deleteTheatre(t.id); toast('Deleted!', 'success'); reload(); }
    catch (e) { toast('Delete failed: ' + e.message, 'error'); }
  };

  const sf = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="ap-content">
      <PageHeader title="Theatres" btnLabel="+ Add Theatre" onAdd={() => open()} />
      {loading ? <Spinner /> : (
        <Tbl cols={['Name','City','Address','Screens','Actions']}
          empty="No theatres yet."
          rows={theatres.map(t => (
            <tr key={t.id}>
              <td className="ap-td-name">{t.name}</td>
              <td>{t.city}, {t.state}</td>
              <td className="ap-td-sec">{t.address}</td>
              <td>{t.totalScreens}</td>
              <td><span className="ap-acts"><EditBtn onClick={() => open(t)} /><DelBtn onClick={() => del(t)} /></span></td>
            </tr>
          ))}
        />
      )}
      {modal && (
        <Modal title={modal === 'edit' ? 'Edit Theatre' : 'Add Theatre'} onClose={() => setModal(null)} onSave={save} saving={saving}>
          <div className="ap-form-grid">
            <FG label="Theatre Name *"><input value={form.name||''} onChange={e => sf('name',e.target.value)} placeholder="e.g. PVR Cinemas" /></FG>
            <FG label="City *"><input value={form.city||''} onChange={e => sf('city',e.target.value)} placeholder="Pune" /></FG>
            <FG label="State"><input value={form.state||''} onChange={e => sf('state',e.target.value)} placeholder="Maharashtra" /></FG>
            <FG label="Pincode"><input value={form.pincode||''} onChange={e => sf('pincode',e.target.value)} /></FG>
            <FG label="Total Screens"><input type="number" value={form.totalScreens||''} onChange={e => sf('totalScreens',e.target.value)} /></FG>
            <div className="ap-fg ap-full"><label className="ap-flabel">Address</label>
              <input value={form.address||''} onChange={e => sf('address',e.target.value)} placeholder="Full address" />
            </div>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── SCREENS ─────────────────────────────────────────────────────────────────
function Screens({ toast }) {
  const { data: screens, loading, reload } = useData(A.getScreens);
  const { data: theatres } = useData(A.getTheatres);
  const [modal, setModal] = useState(false);
  const [form, setForm] = useState({ name:'', theatreId:'', screenType:'STANDARD', totalRows:'8', totalColumns:'10' });
  const [saving, setSaving] = useState(false);

  const save = async () => {
    if (!form.name?.trim() || !form.theatreId) { toast('Name and Theatre are required', 'warning'); return; }
    setSaving(true);
    try {
      await A.createScreen(cleanForm(form));
      toast('Screen created with seats!', 'success');
      setModal(false); reload();
    } catch (e) { toast('Error: ' + e.message, 'error'); }
    setSaving(false);
  };

  const del = async (s) => {
    if (!window.confirm(`Delete screen "${s.name}"?`)) return;
    try { await A.deleteScreen(s.id); toast('Deleted!', 'success'); reload(); }
    catch (e) { toast('Delete failed: ' + e.message, 'error'); }
  };

  const sf = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="ap-content">
      <PageHeader title="Screens" btnLabel="+ Add Screen" onAdd={() => setModal(true)} />
      {loading ? <Spinner /> : (
        <Tbl cols={['Screen Name','Theatre','Type','Rows','Cols','Total Seats','Delete']}
          empty="No screens yet."
          rows={screens.map(s => (
            <tr key={s.id}>
              <td className="ap-td-name">{s.name}</td>
              <td>{s.theatreName}</td>
              <td><span className="badge badge-purple" style={{fontSize:'0.62rem'}}>{s.screenType}</span></td>
              <td>{s.totalRows}</td>
              <td>{s.totalColumns}</td>
              <td>{s.totalSeats}</td>
              <td><DelBtn onClick={() => del(s)} /></td>
            </tr>
          ))}
        />
      )}
      {modal && (
        <Modal title="Add Screen" onClose={() => setModal(false)} onSave={save} saving={saving}>
          <div className="ap-form-grid">
            <FG label="Theatre *">
              <select value={form.theatreId||''} onChange={e => sf('theatreId',e.target.value)}>
                <option value="">-- Select Theatre --</option>
                {theatres.map(t => <option key={t.id} value={t.id}>{t.name}</option>)}
              </select>
            </FG>
            <FG label="Screen Name *"><input value={form.name||''} onChange={e => sf('name',e.target.value)} placeholder="e.g. Screen 1 - IMAX" /></FG>
            <FG label="Screen Type">
              <select value={form.screenType||'STANDARD'} onChange={e => sf('screenType',e.target.value)}>
                <option value="STANDARD">Standard</option>
                <option value="IMAX">IMAX</option>
                <option value="DOLBY">Dolby</option>
                <option value="FOUR_DX">4DX</option>
              </select>
            </FG>
            <FG label="Total Rows"><input type="number" value={form.totalRows||8} onChange={e => sf('totalRows',e.target.value)} /></FG>
            <FG label="Total Columns"><input type="number" value={form.totalColumns||10} onChange={e => sf('totalColumns',e.target.value)} /></FG>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── SHOWS ────────────────────────────────────────────────────────────────────
function Shows({ toast }) {
  const { data: shows, loading, reload } = useData(A.getShows);
  const { data: movies } = useData(A.getMovies);
  const { data: screens } = useData(A.getScreens);
  const [modal, setModal] = useState(false);
  const [form, setForm] = useState({ movieId:'', screenId:'', showDate:'', startTime:'', endTime:'', language:'Hindi', format:'TWO_D' });
  const [saving, setSaving] = useState(false);

  const save = async () => {
    if (!form.movieId || !form.screenId || !form.showDate || !form.startTime) {
      toast('Movie, Screen, Date and Start Time are required', 'warning'); return;
    }
    setSaving(true);
    try {
      await A.createShow(cleanForm(form));
      toast('Show created!', 'success');
      setModal(false); reload();
    } catch (e) { toast('Error: ' + e.message, 'error'); }
    setSaving(false);
  };

  const del = async (s) => {
    if (!window.confirm(`Delete this show?`)) return;
    try { await A.deleteShow(s.id); toast('Deleted!', 'success'); reload(); }
    catch (e) { toast('Delete failed: ' + e.message, 'error'); }
  };

  const changeStatus = async (id, status) => {
    try { await A.updateShowStatus(id, status); toast('Status updated!', 'success'); reload(); }
    catch (e) { toast(e.message, 'error'); }
  };

  const sf = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="ap-content">
      <PageHeader title="Shows" btnLabel="+ Add Show" onAdd={() => setModal(true)} />
      {loading ? <Spinner /> : (
        <Tbl cols={['Movie','Theatre · Screen','Date','Time','Format','Seats Left','Status','Del']}
          empty="No shows yet."
          rows={shows.map(s => (
            <tr key={s.id}>
              <td className="ap-td-name">{s.movieTitle}</td>
              <td className="ap-td-sec">{s.theatreName}<br /><span style={{fontSize:'0.7rem',color:'var(--text-muted)'}}>{s.screenName}</span></td>
              <td>{(() => {
                  const d = s.showDate;
                  if (Array.isArray(d)) return `${d[0]}-${String(d[1]).padStart(2,'0')}-${String(d[2]).padStart(2,'0')}`;
                  return d;
                })()}</td>
              <td className="ap-td-mono">{(() => {
                  const t = s.startTime;
                  if (Array.isArray(t)) return `${String(t[0]).padStart(2,'0')}:${String(t[1]).padStart(2,'0')}`;
                  return typeof t === 'string' ? t.substring(0,5) : t;
                })()}</td>
              <td><span className="badge badge-blue" style={{fontSize:'0.62rem'}}>{s.format?.replace('_',' ')}</span></td>
              <td style={{color: s.availableSeats===0 ? '#ef4444' : 'inherit'}}>{s.availableSeats}</td>
              <td>
                <select className="ap-inline-sel" value={s.status} onChange={e => changeStatus(s.id, e.target.value)}>
                  <option value="ACTIVE">Active</option>
                  <option value="CANCELLED">Cancelled</option>
                  <option value="HOUSEFULL">Housefull</option>
                  <option value="COMPLETED">Completed</option>
                </select>
              </td>
              <td><DelBtn onClick={() => del(s)} /></td>
            </tr>
          ))}
        />
      )}
      {modal && (
        <Modal title="Add Show" onClose={() => setModal(false)} onSave={save} saving={saving}>
          <div className="ap-form-grid">
            <FG label="Movie *">
              <select value={form.movieId||''} onChange={e => sf('movieId',e.target.value)}>
                <option value="">-- Select Movie --</option>
                {movies.map(m => <option key={m.id} value={m.id}>{m.title}</option>)}
              </select>
            </FG>
            <FG label="Screen *">
              <select value={form.screenId||''} onChange={e => sf('screenId',e.target.value)}>
                <option value="">-- Select Screen --</option>
                {screens.map(s => <option key={s.id} value={s.id}>{s.theatreName} — {s.name}</option>)}
              </select>
            </FG>
            <FG label="Show Date *"><input type="date" value={form.showDate||''} onChange={e => sf('showDate',e.target.value)} /></FG>
            <FG label="Start Time *"><input type="time" value={form.startTime||''} onChange={e => sf('startTime',e.target.value)} /></FG>
            <FG label="End Time"><input type="time" value={form.endTime||''} onChange={e => sf('endTime',e.target.value)} /></FG>
            <FG label="Language"><input value={form.language||'Hindi'} onChange={e => sf('language',e.target.value)} /></FG>
            <FG label="Format">
              <select value={form.format||'TWO_D'} onChange={e => sf('format',e.target.value)}>
                <option value="TWO_D">2D</option>
                <option value="THREE_D">3D</option>
                <option value="IMAX">IMAX</option>
                <option value="DOLBY_ATMOS">Dolby Atmos</option>
                <option value="FOUR_DX">4DX</option>
              </select>
            </FG>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── USERS ────────────────────────────────────────────────────────────────────
function Users({ toast }) {
  const { data: users, loading, reload } = useData(A.getUsers);
  const [modal, setModal] = useState(null);
  const [form, setForm] = useState({});
  const [saving, setSaving] = useState(false);

  const open = (u = null) => {
    setForm(u ? {
      id: u.id,
      name: u.name || '',
      email: u.email || '',
      phone: u.phone || '',
      role: u.role || 'CUSTOMER',
      password: '',   // never pre-fill password
    } : { name:'', email:'', phone:'', password:'', role:'CUSTOMER' });
    setModal(u ? 'edit' : 'add');
  };

  const save = async () => {
    if (!form.name?.trim() || !form.email?.trim()) { toast('Name and email are required', 'warning'); return; }
    if (modal === 'add' && !form.password?.trim()) { toast('Password is required', 'warning'); return; }
    setSaving(true);
    try {
      const uc = cleanForm(form);
      if (modal === 'edit') await A.updateUser(form.id, uc);
      else                  await A.createUser(uc);
      toast(`User ${modal === 'edit' ? 'updated' : 'created'}!`, 'success');
      setModal(null); reload();
    } catch (e) { toast('Error: ' + e.message, 'error'); }
    setSaving(false);
  };

  const del = async (u) => {
    if (!window.confirm(`Delete user "${u.name}"?`)) return;
    try { await A.deleteUser(u.id); toast('User deleted!', 'success'); reload(); }
    catch (e) { toast('Delete failed: ' + e.message, 'error'); }
  };

  const changeRole = async (id, role) => {
    try { await A.updateUserRole(id, role); toast('Role updated!', 'success'); reload(); }
    catch (e) { toast(e.message, 'error'); }
  };

  const sf = (k, v) => setForm(p => ({ ...p, [k]: v }));

  return (
    <div className="ap-content">
      <PageHeader title="Users" btnLabel="+ Add User" onAdd={() => open()} />
      {loading ? <Spinner /> : (
        <Tbl cols={['Name','Email','Phone','Role','Actions']}
          empty="No users found."
          rows={users.map(u => (
            <tr key={u.id}>
              <td className="ap-td-name">{u.name}</td>
              <td className="ap-td-sec">{u.email}</td>
              <td>{u.phone || '—'}</td>
              <td>
                <select className="ap-inline-sel" value={u.role||'CUSTOMER'} onChange={e => changeRole(u.id, e.target.value)}>
                  <option value="CUSTOMER">Customer</option>
                  <option value="ADMIN">Admin</option>
                </select>
              </td>
              <td><span className="ap-acts"><EditBtn onClick={() => open(u)} /><DelBtn onClick={() => del(u)} /></span></td>
            </tr>
          ))}
        />
      )}
      {modal && (
        <Modal title={modal === 'edit' ? 'Edit User' : 'Add User'} onClose={() => setModal(null)} onSave={save} saving={saving}>
          <div className="ap-form-grid">
            <FG label="Full Name *"><input value={form.name||''} onChange={e => sf('name',e.target.value)} placeholder="Full name" /></FG>
            <FG label="Email *"><input type="email" value={form.email||''} onChange={e => sf('email',e.target.value)} placeholder="email@example.com" disabled={modal==='edit'} /></FG>
            <FG label="Phone"><input value={form.phone||''} onChange={e => sf('phone',e.target.value)} placeholder="10-digit number" /></FG>
            <FG label={modal==='edit' ? 'New Password (blank = keep)' : 'Password *'}>
              <input type="password" value={form.password||''} onChange={e => sf('password',e.target.value)} placeholder={modal==='edit' ? 'Leave blank to keep current' : 'Min 6 characters'} />
            </FG>
            <FG label="Role">
              <select value={form.role||'CUSTOMER'} onChange={e => sf('role',e.target.value)}>
                <option value="CUSTOMER">Customer</option>
                <option value="ADMIN">Admin</option>
              </select>
            </FG>
          </div>
        </Modal>
      )}
    </div>
  );
}

// ─── BOOKINGS ─────────────────────────────────────────────────────────────────
function Bookings({ toast }) {
  const { data: bookings, loading } = useData(A.getBookings);

  const statusMap = {
    CONFIRMED: ['badge-green',  'Confirmed'],
    PENDING:   ['badge-gold',   'Pending'],
    CANCELLED: ['badge-error',  'Cancelled'],
    EXPIRED:   ['badge-muted',  'Expired'],
  };

  return (
    <div className="ap-content">
      <PageHeader title="Bookings" />
      {loading ? <Spinner /> : (
        <Tbl cols={['Booking Ref','User','Movie','Seats','Amount','Status','Date']}
          empty="No bookings yet."
          rows={bookings.map(b => (
            <tr key={b.id}>
              <td className="ap-td-ref">{b.bookingReference}</td>
              <td>
                <div className="ap-td-name">{b.userName}</div>
                <div className="ap-td-sec">{b.userEmail}</div>
              </td>
              <td className="ap-td-sec">{b.movieTitle}</td>
              <td style={{fontSize:'0.78rem'}}>{b.seatCodes?.join(', ')}</td>
              <td className="ap-td-mono">₹{b.finalAmount?.toFixed(0)}</td>
              <td><Badge val={b.status} map={statusMap} /></td>
              <td className="ap-td-mono">{b.bookedAt?.substring(0,10)}</td>
            </tr>
          ))}
        />
      )}
    </div>
  );
}

function Spinner() {
  return <div style={{display:'flex',justifyContent:'center',padding:'80px'}}><div className="spinner" /></div>;
}
