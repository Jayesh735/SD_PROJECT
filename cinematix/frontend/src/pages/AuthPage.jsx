import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { userApi } from '../services/api';
import { useApp } from '../context/AppContext';
import './AuthPage.css';

export default function AuthPage({ mode = 'login' }) {
  const [isLogin, setIsLogin] = useState(mode === 'login');
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '' });
  const [loading, setLoading] = useState(false);
  const { login, addToast } = useApp();
  const navigate = useNavigate();

  const set = (k, v) => setForm(p => ({ ...p, [k]: v }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      if (isLogin) {
        const res = await userApi.login({ email: form.email, password: form.password });
        const userData = res.data;
        login(userData);
        addToast(`Welcome back, ${userData.name}!`, 'success');
        // Redirect admin to admin panel
        if (userData.role === 'ADMIN') {
          navigate('/admin');
        } else {
          navigate('/');
        }
      } else {
        const res = await userApi.register(form);
        login(res.data);
        addToast(`Welcome to MovieTicket, ${res.data.name}!`, 'success');
        navigate('/');
      }
    } catch (err) {
      addToast(err.message || 'Authentication failed', 'error');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="auth-page page-enter">
      <div className="auth-bg">
        <div className="auth-orb orb-a" />
        <div className="auth-orb orb-b" />
      </div>

      <div className="auth-card card">
        <div className="auth-logo">
          <span style={{ fontSize: '2rem' }}>🎬</span>
          <span style={{ fontFamily: 'var(--font-display)', fontSize: '1.5rem', letterSpacing: '0.06em' }}>
            Movie<span style={{ color: 'var(--teal-bright)' }}>Ticket</span>
          </span>
        </div>

        <h2 className="auth-title">{isLogin ? 'Welcome Back' : 'Create Account'}</h2>
        <p className="auth-sub">
          {isLogin ? 'Sign in to book amazing movies' : 'Join thousands of movie lovers'}
        </p>

        <form className="auth-form" onSubmit={handleSubmit}>
          {!isLogin && (
            <div className="field-group">
              <label className="field-label">Full Name</label>
              <input placeholder="Your full name" value={form.name}
                onChange={e => set('name', e.target.value)} required />
            </div>
          )}
          <div className="field-group">
            <label className="field-label">Email Address</label>
            <input type="email" placeholder="you@example.com" value={form.email}
              onChange={e => set('email', e.target.value)} required />
          </div>
          {!isLogin && (
            <div className="field-group">
              <label className="field-label">Phone Number</label>
              <input placeholder="10-digit mobile number" value={form.phone}
                onChange={e => set('phone', e.target.value)} />
            </div>
          )}
          <div className="field-group">
            <label className="field-label">Password</label>
            <input type="password" placeholder="••••••••" value={form.password}
              onChange={e => set('password', e.target.value)} required minLength={6} />
          </div>
          <button className="btn btn-primary auth-submit" type="submit" disabled={loading}>
            {loading
              ? <><span className="spinner" style={{ width: 18, height: 18, borderWidth: 2 }} /> Please wait...</>
              : isLogin ? 'Sign In' : 'Create Account'
            }
          </button>
        </form>

        <div className="teal-line" />

        <p className="auth-switch">
          {isLogin ? "Don't have an account? " : 'Already have an account? '}
          <button className="switch-btn" onClick={() => setIsLogin(!isLogin)}>
            {isLogin ? 'Register here' : 'Sign in'}
          </button>
        </p>

        {isLogin && (
          <div className="demo-creds">
            <div style={{ fontSize: '0.72rem', color: 'var(--text-muted)', marginBottom: 8, textAlign: 'center' }}>
              Quick login:
            </div>
            <div style={{ display: 'flex', gap: 8 }}>
              <button className="demo-btn" style={{ flex: 1 }}
                onClick={() => setForm(p => ({ ...p, email: 'admin@movieticket.com', password: 'admin123' }))}>
                Admin
              </button>
              <button className="demo-btn" style={{ flex: 1 }}
                onClick={() => setForm(p => ({ ...p, email: 'rahul@example.com', password: 'password123' }))}>
                User
              </button>
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
