import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import MovieCard from '../components/movies/MovieCard';
import { movieApi } from '../services/api';
import './HomePage.css';

export default function HomePage() {
  const [nowShowing, setNowShowing] = useState([]);
  const [upcoming, setUpcoming]     = useState([]);
  const [search, setSearch]         = useState('');
  const [loading, setLoading]       = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    Promise.all([movieApi.getNowShowing(), movieApi.getUpcoming()])
      .then(([ns, up]) => {
        setNowShowing(ns.data || []);
        setUpcoming(up.data || []);
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    if (search.trim()) navigate(`/search?q=${encodeURIComponent(search.trim())}`);
  };

  if (loading) return (
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', height: '60vh' }}>
      <div className="spinner" />
    </div>
  );

  return (
    <div className="home-page page-enter">
      {/* Hero */}
      <section className="hero">
        <div className="hero-bg">
          <div className="hero-orb orb-1" />
          <div className="hero-orb orb-2" />
          <div className="grid-overlay" />
        </div>
        <div className="hero-content container">
          <div className="hero-tag">
            <span className="badge badge-teal">◈ Premium Experience</span>
          </div>
          <h1 className="hero-title">
            YOUR NEXT<br />
            <span className="hero-accent">GREAT FILM</span><br />
            AWAITS
          </h1>
          <p className="hero-sub">
            Book tickets for the latest blockbusters. Reserve your perfect seat.<br />
            Experience cinema the way it's meant to be.
          </p>

          {/* Search */}
          <form className="hero-search" onSubmit={handleSearch}>
            <span className="search-icon">⌕</span>
            <input
              type="text"
              placeholder="Search movies, genres, languages..."
              value={search}
              onChange={e => setSearch(e.target.value)}
              className="search-input"
            />
            <button type="submit" className="btn btn-primary search-btn">Search</button>
          </form>

          {/* Quick stats */}
          <div className="hero-stats">
            {[['500+', 'Movies'], ['120+', 'Theatres'], ['50K+', 'Daily Bookings']].map(([n, l]) => (
              <div key={l} className="hero-stat">
                <span className="stat-num">{n}</span>
                <span className="stat-label">{l}</span>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Now Showing */}
      <section className="movies-section container">
        <div className="section-header">
          <div>
            <h2>Now <span style={{ color: 'var(--teal-bright)' }}>Showing</span></h2>
            <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginTop: 4 }}>
              Book your seats before they're gone
            </p>
          </div>
          <button className="btn btn-ghost" onClick={() => navigate('/movies')}>View All →</button>
        </div>
        <div className="teal-line" />
        <div className="grid-4">
          {nowShowing.map(movie => <MovieCard key={movie.id} movie={movie} />)}
        </div>
      </section>

      {/* Upcoming */}
      {upcoming.length > 0 && (
        <section className="movies-section container">
          <div className="section-header">
            <div>
              <h2>Coming <span style={{ color: 'var(--gold)' }}>Soon</span></h2>
              <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem', marginTop: 4 }}>
                Don't miss these upcoming releases
              </p>
            </div>
          </div>
          <div className="teal-line" />
          <div className="grid-4">
            {upcoming.map(movie => <MovieCard key={movie.id} movie={movie} />)}
          </div>
        </section>
      )}

      {/* Features */}
      <section className="features-section container">
        <h2 style={{ textAlign: 'center', marginBottom: 8 }}>
          Why <span style={{ color: 'var(--teal-bright)' }}>MovieTicket</span>
        </h2>
        <p style={{ textAlign: 'center', color: 'var(--text-muted)', marginBottom: 40 }}>
          Built for film lovers, by film lovers
        </p>
        <div className="features-grid">
          {[
            { icon: '🎭', title: 'Smart Seat Selection', desc: 'Real-time seat map with live availability. Pick your perfect spot before anyone else.' },
            { icon: '⚡', title: 'Instant Booking', desc: 'Seats locked for 10 minutes while you pay. No sudden "sold out" surprises.' },
            { icon: '🔒', title: 'Secure Payments', desc: 'UPI, Cards, Net Banking — all with 256-bit encryption and zero data storage.' },
            { icon: '🎟️', title: 'Instant E-Tickets', desc: 'Booking confirmed? Your ticket arrives instantly. No queues, no waiting.' },
          ].map(f => (
            <div key={f.title} className="feature-card card">
              <div className="feature-icon">{f.icon}</div>
              <h4 className="feature-title">{f.title}</h4>
              <p className="feature-desc">{f.desc}</p>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
