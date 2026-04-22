import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { bookingApi } from '../services/api';
import { useApp } from '../context/AppContext';
import './MyBookingsPage.css';

const STATUS_STYLES = {
  CONFIRMED: { bg: 'rgba(34,197,94,0.1)', color: '#4ade80', border: '#15803d', label: '✓ Confirmed' },
  PENDING:   { bg: 'rgba(245,200,66,0.1)', color: '#fde68a', border: '#b8962e', label: '⏳ Pending' },
  CANCELLED: { bg: 'rgba(239,68,68,0.1)', color: '#fca5a5', border: '#991b1b', label: '✕ Cancelled' },
  EXPIRED:   { bg: 'rgba(107,114,128,0.1)', color: '#9ca3af', border: '#374151', label: '⌛ Expired' },
};

export default function MyBookingsPage() {
  const { user, addToast } = useApp();
  const navigate = useNavigate();
  const [bookings, setBookings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!user) { navigate('/login'); return; }
    bookingApi.getUserBookings(user.id)
      .then(r => setBookings(r.data || []))
      .catch(() => addToast('Failed to load bookings', 'error'))
      .finally(() => setLoading(false));
  }, [user]);

  if (loading) return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '60vh' }}>
      <div className="spinner" />
    </div>
  );

  return (
    <div className="bookings-page page-enter container">
      <div className="bookings-header">
        <h1>My <span style={{ color: 'var(--teal-bright)' }}>Tickets</span></h1>
        <p style={{ color: 'var(--text-muted)', marginTop: 4 }}>
          {bookings.length} booking{bookings.length !== 1 ? 's' : ''} found
        </p>
      </div>
      <div className="teal-line" />

      {bookings.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">🎟️</div>
          <h3>No Bookings Yet</h3>
          <p>You haven't booked any tickets yet. Find a great film to watch!</p>
          <button className="btn btn-primary" onClick={() => navigate('/')}>
            Browse Movies
          </button>
        </div>
      ) : (
        <div className="bookings-list">
          {bookings.map(b => {
            const style = STATUS_STYLES[b.status] || STATUS_STYLES.EXPIRED;
            return (
              <div key={b.id} className="booking-ticket card">
                {/* Left accent */}
                <div className="ticket-accent" style={{ background: style.color, opacity: 0.6 }} />

                <div className="ticket-body">
                  <div className="ticket-top">
                    <div>
                      <h3 className="ticket-movie">{b.movieTitle}</h3>
                      <div className="ticket-theatre">{b.theatreName} · {b.screenName}</div>
                    </div>
                    <div className="ticket-status" style={{ background: style.bg, color: style.color, border: `1px solid ${style.border}`, borderRadius: 'var(--radius-sm)', padding: '4px 12px', fontSize: '0.8rem', fontWeight: 700 }}>
                      {style.label}
                    </div>
                  </div>

                  <div className="ticket-divider">
                    <div className="notch notch-l" />
                    <div className="dashed-line" />
                    <div className="notch notch-r" />
                  </div>

                  <div className="ticket-details">
                    <div className="ticket-detail">
                      <span className="detail-key">Date & Time</span>
                      <span className="detail-val">{b.showDate} · {b.showTime?.substring(0, 5)}</span>
                    </div>
                    <div className="ticket-detail">
                      <span className="detail-key">Seats</span>
                      <span className="detail-val">{b.seatCodes?.join(', ')}</span>
                    </div>
                    <div className="ticket-detail">
                      <span className="detail-key">Amount Paid</span>
                      <span className="detail-val" style={{ color: 'var(--teal-bright)', fontFamily: 'var(--font-mono)' }}>
                        ₹{b.finalAmount?.toFixed(2)}
                      </span>
                    </div>
                    <div className="ticket-detail">
                      <span className="detail-key">Booking Ref</span>
                      <span className="detail-val" style={{ fontFamily: 'var(--font-mono)', fontSize: '0.8rem' }}>
                        {b.bookingReference}
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
