import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import MovieCard from '../components/movies/MovieCard';
import { movieApi } from '../services/api';

export default function SearchPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const query   = searchParams.get('q') || '';
  const [results, setResults]   = useState([]);
  const [loading, setLoading]   = useState(false);
  const [input, setInput]       = useState(query);

  useEffect(() => {
    if (!query.trim()) { setResults([]); return; }
    setLoading(true);
    movieApi.search(query)
      .then(r => setResults(r.data || []))
      .catch(() => setResults([]))
      .finally(() => setLoading(false));
  }, [query]);

  const handleSearch = (e) => {
    e.preventDefault();
    if (input.trim()) setSearchParams({ q: input.trim() });
  };

  return (
    <div style={{ padding: '40px 0 80px' }} className="page-enter">
      <div className="container">
        <h1 style={{ marginBottom: 24 }}>Search <span style={{ color: 'var(--teal-bright)' }}>Movies</span></h1>

        <form onSubmit={handleSearch} style={{ display: 'flex', gap: 12, maxWidth: 560, marginBottom: 40 }}>
          <input value={input} onChange={e => setInput(e.target.value)}
            placeholder="Movie name, genre, language..." style={{ flex: 1 }} />
          <button className="btn btn-primary" type="submit" style={{ flexShrink: 0 }}>Search</button>
        </form>

        {loading && <div style={{ textAlign: 'center', padding: 60 }}><div className="spinner" /></div>}

        {!loading && query && (
          <>
            <p style={{ color: 'var(--text-muted)', marginBottom: 24, fontSize: '0.88rem' }}>
              {results.length} result{results.length !== 1 ? 's' : ''} for "<strong style={{ color: 'var(--text-primary)' }}>{query}</strong>"
            </p>
            {results.length === 0 ? (
              <div style={{ textAlign: 'center', padding: 60, color: 'var(--text-muted)' }}>
                <p style={{ fontSize: '2rem', marginBottom: 16 }}>🎬</p>
                <p>No movies found. Try a different search.</p>
              </div>
            ) : (
              <div className="grid-4">
                {results.map(m => <MovieCard key={m.id} movie={m} />)}
              </div>
            )}
          </>
        )}
      </div>
    </div>
  );
}
