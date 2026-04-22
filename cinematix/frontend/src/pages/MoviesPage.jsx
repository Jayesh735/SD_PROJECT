import React, { useState, useEffect } from 'react';
import MovieCard from '../components/movies/MovieCard';
import { movieApi } from '../services/api';

export default function MoviesPage() {
  const [nowShowing, setNowShowing] = useState([]);
  const [upcoming, setUpcoming]     = useState([]);
  const [filter, setFilter]         = useState('ALL');
  const [loading, setLoading]       = useState(true);

  useEffect(() => {
    Promise.all([movieApi.getNowShowing(), movieApi.getUpcoming()])
      .then(([ns, up]) => { setNowShowing(ns.data || []); setUpcoming(up.data || []); })
      .finally(() => setLoading(false));
  }, []);

  const all = [
    ...nowShowing.map(m => ({ ...m, _tag: 'NOW_SHOWING' })),
    ...upcoming.map(m  => ({ ...m, _tag: 'UPCOMING' })),
  ];
  const visible = filter === 'ALL' ? all
    : filter === 'NOW_SHOWING' ? nowShowing
    : upcoming;

  return (
    <div style={{ padding: '40px 0 80px' }} className="page-enter">
      <div className="container">
        <h1 style={{ marginBottom: 8 }}>All <span style={{ color: 'var(--teal-bright)' }}>Movies</span></h1>
        <div className="teal-line" />

        <div style={{ display: 'flex', gap: 10, margin: '24px 0' }}>
          {[['ALL','All Movies'], ['NOW_SHOWING','Now Showing'], ['UPCOMING','Upcoming']].map(([val, label]) => (
            <button key={val}
              className={`btn ${filter === val ? 'btn-primary' : 'btn-ghost'}`}
              style={{ padding: '8px 18px', fontSize: '0.85rem' }}
              onClick={() => setFilter(val)}>
              {label}
            </button>
          ))}
        </div>

        {loading ? (
          <div style={{ textAlign: 'center', padding: 80 }}><div className="spinner" /></div>
        ) : visible.length === 0 ? (
          <p style={{ color: 'var(--text-muted)', padding: '60px 0', textAlign: 'center' }}>No movies found.</p>
        ) : (
          <div className="grid-4">
            {visible.map(m => <MovieCard key={m.id} movie={m} />)}
          </div>
        )}
      </div>
    </div>
  );
}
