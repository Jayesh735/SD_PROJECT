import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { movieApi } from '../services/api';
import { useApp } from '../context/AppContext';
import { format, addDays } from 'date-fns';
import './MovieDetailPage.css';

const FORMAT_LABELS = { TWO_D: '2D', THREE_D: '3D', IMAX: 'IMAX', FOUR_DX: '4DX', DOLBY_ATMOS: 'DOLBY' };

export default function MovieDetailPage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { addToast } = useApp();

  const [movie, setMovie]     = useState(null);
  const [shows, setShows]     = useState([]);
  const [selDate, setSelDate] = useState(format(new Date(), 'yyyy-MM-dd'));
  const [loading, setLoading] = useState(true);

  const dates = Array.from({ length: 7 }, (_, i) => {
    const d = addDays(new Date(), i);
    return { iso: format(d, 'yyyy-MM-dd'), day: format(d, 'EEE'), date: format(d, 'd'), month: format(d, 'MMM') };
  });

  useEffect(() => {
    movieApi.getMovie(id)
      .then(r => setMovie(r.data))
      .catch(() => addToast('Failed to load movie', 'error'));
  }, [id]);

  useEffect(() => {
    if (!id) return;
    setLoading(true);
    movieApi.getShows(id, selDate, '')
      .then(r => setShows(r.data || []))
      .catch(() => setShows([]))
      .finally(() => setLoading(false));
  }, [id, selDate]);

  if (!movie) return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '60vh' }}>
      <div className="spinner" />
    </div>
  );

  // Group shows by theatre
  const byTheatre = shows.reduce((acc, show) => {
    const key = show.theatreId;
    if (!acc[key]) acc[key] = { name: show.theatreName, address: show.theatreAddress, shows: [] };
    acc[key].shows.push(show);
    return acc;
  }, {});

  const statusColor = { ACTIVE: 'var(--teal-bright)', HOUSEFULL: '#ef4444', CANCELLED: '#6b7280' };

  return (
    <div className="movie-detail page-enter">
      {/* Hero backdrop */}
      <div className="detail-hero">
        <div className="detail-backdrop" style={{
          backgroundImage: `url(${movie.posterUrl})`,
        }} />
        <div className="detail-backdrop-overlay" />

        <div className="detail-hero-content container">
          <div className="detail-poster-wrap">
            <img src={movie.posterUrl} alt={movie.title} className="detail-poster"
              onError={e => e.target.src = 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&h=600&fit=crop'} />
          </div>

          <div className="detail-info">
            <div className="detail-badges">
              
              {movie.imdbScore && (
                <span className="badge badge-gold">★ {movie.imdbScore} IMDB</span>
              )}
              <span className="badge badge-purple">{movie.language}</span>
            </div>

            <h1 className="detail-title">{movie.title}</h1>

            <div className="detail-meta">
              <span>🎭 {movie.genre}</span>
              <span>⏱ {movie.durationMinutes} min</span>
              <span>📅 {movie.releaseDate}</span>
            </div>

            <p className="detail-desc">{movie.description}</p>

            {movie.status === 'UPCOMING' && (
              <div className="upcoming-note">
                <span>🔔</span> Releasing soon — stay tuned!
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Shows section */}
      {movie.status === 'NOW_SHOWING' && (
        <div className="shows-section container">
          <h2 style={{ marginBottom: 24 }}>Book <span style={{ color: 'var(--teal-bright)' }}>Tickets</span></h2>

          {/* Date selector */}
          <div className="date-strip">
            {dates.map(d => (
              <button
                key={d.iso}
                className={`date-btn ${selDate === d.iso ? 'active' : ''}`}
                onClick={() => setSelDate(d.iso)}
              >
                <span className="date-day">{d.day}</span>
                <span className="date-num">{d.date}</span>
                <span className="date-month">{d.month}</span>
              </button>
            ))}
          </div>

          <div className="teal-line" />

          {loading ? (
            <div style={{ textAlign: 'center', padding: 60 }}><div className="spinner" /></div>
          ) : Object.keys(byTheatre).length === 0 ? (
            <div className="no-shows">
              <p>😔 No shows available for this date.</p>
              <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginTop: 8 }}>
                Try selecting a different date.
              </p>
            </div>
          ) : (
            <div className="theatre-list">
              {Object.values(byTheatre).map(theatre => (
                <div key={theatre.name} className="theatre-card card">
                  <div className="theatre-header">
                    <div>
                      <h3 className="theatre-name">🎬 {theatre.name}</h3>
                      <p className="theatre-address">{theatre.address}</p>
                    </div>
                  </div>
                  <div className="show-timings">
                    {theatre.shows.map(show => (
                      <button
                        key={show.id}
                        className={`timing-btn ${show.status !== 'ACTIVE' ? 'disabled' : ''} ${show.availableSeats < 10 ? 'almost-full' : ''}`}
                        onClick={() => show.status === 'ACTIVE' && navigate(`/show/${show.id}/seats`)}
                        disabled={show.status !== 'ACTIVE'}
                        title={`${show.availableSeats} seats available`}
                      >
                        <span className="timing-time">{show.startTime?.substring(0, 5)}</span>
                        <span className={`badge badge-${FORMAT_LABELS[show.format] === 'IMAX' ? 'purple' : FORMAT_LABELS[show.format] === 'DOLBY' ? 'blue' : 'teal'}`}
                          style={{ fontSize: '0.6rem', padding: '2px 6px' }}>
                          {FORMAT_LABELS[show.format] || show.format}
                        </span>
                        {show.status === 'HOUSEFULL' && <span className="full-tag">FULL</span>}
                        {show.availableSeats < 10 && show.status === 'ACTIVE' && (
                          <span style={{ fontSize: '0.65rem', color: '#f87171' }}>
                            {show.availableSeats} left
                          </span>
                        )}
                      </button>
                    ))}
                  </div>
                </div>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
  );
}
