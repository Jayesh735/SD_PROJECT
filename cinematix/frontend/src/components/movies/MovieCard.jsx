import React from 'react';
import { useNavigate } from 'react-router-dom';
import './MovieCard.css';

export default function MovieCard({ movie }) {
  const navigate = useNavigate();

  const handleBook = (e) => {
    e.stopPropagation();
    navigate(`/movie/${movie.id}`);
  };

  return (
    <div className="movie-card" onClick={() => navigate(`/movie/${movie.id}`)}>
      <div className="movie-poster-wrap">
        <img
          src={movie.posterUrl || 'https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=400&h=600&fit=crop'}
          alt={movie.title}
          className="movie-poster"
          onError={e => e.target.src = 'https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=400&h=600&fit=crop'}
        />
        <div className="poster-overlay">
          {movie.imdbScore && (
            <div className="imdb-badge">★ {movie.imdbScore}</div>
          )}
          <span className={`badge ${movie.status === 'NOW_SHOWING' ? 'badge-teal' : 'badge-gold'}`}
            style={{ fontSize: '0.6rem', padding: '2px 8px' }}>
            {movie.status === 'NOW_SHOWING' ? 'Now Showing' : 'Coming Soon'}
          </span>
        </div>
        <div className="poster-hover-overlay">
          <button className="btn btn-primary" onClick={handleBook}
            style={{ fontSize: '0.82rem', padding: '10px 20px' }}>
            {movie.status === 'NOW_SHOWING' ? 'Book Now' : 'Details'}
          </button>
        </div>
      </div>
      <div className="movie-info">
        <h4 className="movie-title">{movie.title}</h4>
        <p className="movie-meta">{movie.genre}</p>
        <div className="movie-footer">
          <span className="movie-lang">{movie.language}</span>
          <span className="movie-dur">{movie.durationMinutes} min</span>
        </div>
      </div>
    </div>
  );
}
