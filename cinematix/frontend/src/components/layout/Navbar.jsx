import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useApp } from '../../context/AppContext';
import './Navbar.css';

export default function Navbar() {
  const { user, logout } = useApp();
  const navigate = useNavigate();
  const [menuOpen, setMenuOpen] = useState(false);
  const [searchVal, setSearchVal] = useState('');

  const handleLogout = () => { logout(); navigate('/'); setMenuOpen(false); };

  const handleSearch = (e) => {
    e.preventDefault();
    if (searchVal.trim()) { navigate(`/search?q=${encodeURIComponent(searchVal.trim())}`); setSearchVal(''); }
  };

  return (
    <nav className="navbar">
      <div className="navbar-inner container">
        {/* Logo */}
        <Link to="/" className="navbar-logo">
          <span className="logo-icon">🎬</span>
          <span className="logo-text">Movie<span className="logo-accent">Ticket</span></span>
        </Link>

        {/* Search bar */}
        <form className="navbar-search" onSubmit={handleSearch}>
          <input
            value={searchVal}
            onChange={e => setSearchVal(e.target.value)}
            placeholder="Search movies..."
            className="nav-search-input"
          />
          <button type="submit" className="nav-search-btn">⌕</button>
        </form>

        {/* Nav links */}
        <div className="navbar-links">
          <Link to="/movies" className="nav-link">Movies</Link>
          {user && <Link to="/my-bookings" className="nav-link">My Tickets</Link>}
          {user?.role === 'ADMIN' && (
            <Link to="/admin" className="nav-link admin-link">⚙ Admin</Link>
          )}
        </div>

        {/* Auth */}
        <div className="navbar-auth">
          {user ? (
            <div className="user-menu">
              <div className="user-avatar" onClick={() => setMenuOpen(!menuOpen)}>
                {user.name.charAt(0).toUpperCase()}
              </div>
              {menuOpen && (
                <div className="dropdown">
                  <div className="dropdown-user">{user.name}</div>
                  <div className="dropdown-email">{user.email}</div>
                  {user.role === 'ADMIN' && (
                    <div style={{ marginTop: 4 }}><span className="badge badge-teal" style={{ fontSize: '0.62rem' }}>ADMIN</span></div>
                  )}
                  <div className="teal-line" style={{ margin: '8px 0' }} />
                  <Link to="/my-bookings" className="dropdown-item" onClick={() => setMenuOpen(false)}>My Tickets</Link>
                  {user.role === 'ADMIN' && (
                    <Link to="/admin" className="dropdown-item" onClick={() => setMenuOpen(false)}>Admin Panel</Link>
                  )}
                  <button className="dropdown-item danger" onClick={handleLogout}>Sign Out</button>
                </div>
              )}
            </div>
          ) : (
            <div className="auth-btns">
              <Link to="/login" className="btn btn-outline" style={{ padding: '8px 18px', fontSize: '0.83rem' }}>Sign In</Link>
              <Link to="/register" className="btn btn-primary" style={{ padding: '8px 18px', fontSize: '0.83rem' }}>Join Now</Link>
            </div>
          )}
        </div>
      </div>
    </nav>
  );
}
