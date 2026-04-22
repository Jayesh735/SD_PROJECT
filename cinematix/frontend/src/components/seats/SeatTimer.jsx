import React, { useState, useEffect } from 'react';

export default function SeatTimer({ expiresAt, onExpire }) {
  const [timeLeft, setTimeLeft] = useState(null);

  useEffect(() => {
    if (!expiresAt) return;
    const interval = setInterval(() => {
      const now = new Date().getTime();
      const exp = new Date(expiresAt).getTime();
      const diff = Math.max(0, Math.floor((exp - now) / 1000));
      setTimeLeft(diff);
      if (diff === 0) { clearInterval(interval); onExpire?.(); }
    }, 1000);
    return () => clearInterval(interval);
  }, [expiresAt, onExpire]);

  if (timeLeft === null) return null;

  const mins = Math.floor(timeLeft / 60);
  const secs = timeLeft % 60;
  const isUrgent = timeLeft < 60;
  const pct = (timeLeft / 600) * 100;

  return (
    <div style={{
      background: isUrgent ? 'rgba(239,68,68,0.1)' : 'rgba(245,200,66,0.08)',
      border: `1px solid ${isUrgent ? '#ef4444' : 'var(--gold-dim)'}`,
      borderRadius: 'var(--radius-sm)',
      padding: '10px 16px',
      display: 'flex',
      alignItems: 'center',
      gap: 12,
    }}>
      <span style={{ fontSize: '1.2rem' }}>⏱</span>
      <div style={{ flex: 1 }}>
        <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginBottom: 4 }}>
          Seats reserved for
        </div>
        <div style={{
          fontFamily: 'var(--font-mono)',
          fontSize: '1.4rem',
          fontWeight: 700,
          color: isUrgent ? '#f87171' : 'var(--gold)',
          animation: isUrgent ? 'pulse-gold 0.8s ease infinite' : 'none'
        }}>
          {String(mins).padStart(2, '0')}:{String(secs).padStart(2, '0')}
        </div>
      </div>
      {/* Progress bar */}
      <div style={{ width: 60, height: 4, background: 'var(--bg-elevated)', borderRadius: 2, overflow: 'hidden' }}>
        <div style={{
          height: '100%',
          width: `${pct}%`,
          background: isUrgent ? '#ef4444' : 'var(--gold)',
          borderRadius: 2,
          transition: 'width 1s linear',
        }} />
      </div>
    </div>
  );
}
