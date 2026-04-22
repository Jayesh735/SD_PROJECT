import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { seatApi, bookingApi } from '../services/api';
import { useApp } from '../context/AppContext';
import SeatTimer from '../components/seats/SeatTimer';
import PaymentForm from '../components/payment/PaymentForm';
import './SeatSelectionPage.css';

const getSessionId = () => {
  let sid = sessionStorage.getItem('cinematix_sid');
  if (!sid) {
    sid = 'SID_' + Date.now() + '_' + Math.random().toString(36).substr(2,9).toUpperCase();
    sessionStorage.setItem('cinematix_sid', sid);
  }
  return sid;
};

const STEP = { SELECT: 1, PAYMENT: 2, CONFIRM: 3 };

const CAT_STYLE = {
  RECLINER:  { bg:'rgba(168,85,247,0.25)',  border:'#7c3aed' },
  PREMIUM:   { bg:'rgba(59,130,246,0.25)',  border:'#1d4ed8' },
  EXECUTIVE: { bg:'rgba(0,212,200,0.18)',   border:'#006b65' },
  NORMAL:    { bg:'rgba(51,68,102,0.45)',   border:'#334466' },
};

export default function SeatSelectionPage() {
  const { showId } = useParams();
  const navigate = useNavigate();
  const { user, addToast } = useApp();
  const sessionId = getSessionId();

  const [step, setStep]               = useState(STEP.SELECT);
  const [seats, setSeats]             = useState([]);
  const [selectedIds, setSelectedIds] = useState([]);
  const [lockData, setLockData]       = useState(null);
  const [booking, setBooking]         = useState(null);
  const [confirmation, setConfirm]    = useState(null);
  const [loading, setLoading]         = useState(true);
  const [locking, setLocking]         = useState(false);
  const [paying, setPaying]           = useState(false);

  const loadSeats = useCallback(() => {
    seatApi.getShowSeats(showId, sessionId)
      .then(r => { setSeats(r.data || []); setLoading(false); })
      .catch(() => setLoading(false));
  }, [showId, sessionId]);

  useEffect(() => {
    loadSeats();
    const iv = setInterval(loadSeats, 8000);
    return () => clearInterval(iv);
  }, [loadSeats]);

  const rows = seats.reduce((acc, s) => {
    if (!acc[s.rowLabel]) acc[s.rowLabel] = [];
    acc[s.rowLabel].push(s);
    return acc;
  }, {});
  const sortedRows = Object.keys(rows).sort();
  const catPrice   = seats.reduce((acc, s) => { if (!acc[s.category] && s.price) acc[s.category] = s.price; return acc; }, {});
  const catsPresent = ['RECLINER','PREMIUM','EXECUTIVE','NORMAL'].filter(c => seats.some(s => s.category === c));

  const getSeatState = (seat) => {
    if (selectedIds.includes(seat.id))      return 'selected';
    if (seat.status === 'BOOKED')           return 'booked';
    if (seat.status === 'LOCKED' && !seat.lockedByMe) return 'locked';
    if (seat.status === 'LOCKED' &&  seat.lockedByMe) return 'mine';
    return 'avail';
  };

  const toggleSeat = (seat) => {
    if (step !== STEP.SELECT || seat.status === 'BOOKED') return;
    if (seat.status === 'LOCKED' && !seat.lockedByMe)     return;
    setSelectedIds(p => p.includes(seat.id) ? p.filter(id => id !== seat.id) : [...p, seat.id]);
  };

  const selectedSeats = seats.filter(s => selectedIds.includes(s.id));
  const totalPrice    = selectedSeats.reduce((sum, s) => sum + (s.price || 0), 0);
  const convFee       = Math.round(totalPrice * 0.03 * 100) / 100;
  const finalPrice    = totalPrice + convFee;

  const handleProceed = async () => {
    if (!user)                  { addToast('Login required to book tickets', 'warning'); navigate('/login'); return; }
    if (selectedIds.length < 1) { addToast('Select at least one seat', 'warning'); return; }
    if (selectedIds.length > 10){ addToast('Maximum 10 seats per booking', 'warning'); return; }
    setLocking(true);
    try {
      const lkRes = await seatApi.lockSeats({ showId: Number(showId), showSeatIds: selectedIds, sessionId });
      setLockData(lkRes.data);
      const bkRes = await bookingApi.initiate({ showId: Number(showId), showSeatIds: selectedIds, sessionId, userId: user.id });
      setBooking(bkRes.data);
      setStep(STEP.PAYMENT);
      addToast('Seats reserved! 10 minutes to complete payment.', 'success');
    } catch (err) {
      addToast(err.message || 'Could not reserve seats. Please retry.', 'error');
      loadSeats();
    } finally { setLocking(false); }
  };

  const handlePayment = async (fields) => {
    if (!booking) return;
    setPaying(true);
    try {
      const res = await bookingApi.processPayment({ bookingId: booking.id, sessionId, ...fields });
      if (res.data.success) {
        setConfirm(res.data); setStep(STEP.CONFIRM);
        addToast('🎉 Booking confirmed! Enjoy the movie!', 'success');
      } else {
        addToast(res.data.message || 'Payment failed. Try again.', 'error');
      }
    } catch (err) { addToast(err.message || 'Payment error', 'error'); }
    finally { setPaying(false); }
  };

  const handleBack = async () => {
    try { await seatApi.releaseSeats(sessionId); } catch (_) {}
    setStep(STEP.SELECT); setLockData(null); setSelectedIds([]); setBooking(null);
    loadSeats();
  };

  if (loading) return (
    <div style={{ display:'flex', justifyContent:'center', alignItems:'center', height:'60vh' }}>
      <div className="spinner" />
    </div>
  );

  return (
    <div className="seat-page page-enter">

      {/* Step indicator */}
      <div className="steps-bar">
        <div className="container">
          <div className="steps">
            {['Select Seats','Payment','Confirmation'].map((label, i) => (
              <React.Fragment key={label}>
                <div className={`step-item ${step >= i+1 ? 'active' : ''} ${step === i+1 ? 'current' : ''}`}>
                  <div className="step-circle">{step > i+1 ? '✓' : i+1}</div>
                  <span className="step-text">{label}</span>
                </div>
                {i < 2 && <div className={`step-line ${step > i+1 ? 'done' : ''}`} />}
              </React.Fragment>
            ))}
          </div>
        </div>
      </div>

      <div className="seat-body container">

        {/* ─── STEP 1: SEAT MAP ─── */}
        {step === STEP.SELECT && (
          <div className="two-col-layout">
            <div className="map-col">
              <div style={{ marginBottom:28 }}>
                <h2>Select <span style={{ color:'var(--teal-bright)' }}>Seats</span></h2>
                <p style={{ color:'var(--text-muted)', fontSize:'0.85rem', marginTop:6 }}>
                  Available seats are coloured by category. Click to select. Green = selected.
                </p>
              </div>

              {/* Screen visual */}
              <div className="screen-section">
                <div className="screen-shape">
                  <span className="screen-text">SCREEN</span>
                </div>
                <div className="screen-light-beam" />
              </div>

              {/* Category rows with dividers */}
              <div className="seat-matrix">
                {(() => {
                  let lastCat = null;
                  return sortedRows.map(rowLabel => {
                    const rowSeats    = rows[rowLabel].sort((a,b) => a.seatNumber - b.seatNumber);
                    const rowCat      = rowSeats[0]?.category;
                    const showDivider = rowCat !== lastCat;
                    lastCat           = rowCat;
                    const catStyle    = CAT_STYLE[rowCat] || CAT_STYLE.NORMAL;
                    const catLabel    = rowCat ? rowCat.charAt(0) + rowCat.slice(1).toLowerCase() : '';
                    return (
                      <React.Fragment key={rowLabel}>
                        {showDivider && (
                          <div className="cat-divider">
                            <div className="cat-line" />
                            <span className="cat-label" style={{ color: catStyle.border }}>
                              {catLabel} — ₹{catPrice[rowCat]?.toFixed(0) || '—'}
                            </span>
                            <div className="cat-line" />
                          </div>
                        )}
                        <div className="seat-row-wrap">
                          <span className="row-id">{rowLabel}</span>
                          <div className="row-seats">
                            {rowSeats.map(seat => {
                              const state = getSeatState(seat);
                              return (
                                <button
                                  key={seat.id}
                                  className={`seat-btn seat-${state}`}
                                  style={state === 'avail' ? { background: catStyle.bg, borderColor: catStyle.border } : {}}
                                  onClick={() => toggleSeat(seat)}
                                  disabled={state === 'booked' || state === 'locked'}
                                  title={`${seat.seatCode} · ${seat.category} · ₹${seat.price?.toFixed(0)}`}
                                >
                                  {seat.seatNumber}
                                </button>
                              );
                            })}
                          </div>
                          <span className="row-id">{rowLabel}</span>
                        </div>
                      </React.Fragment>
                    );
                  });
                })()}
              </div>

              {/* Legend */}
              <div className="legend-bar">
                {catsPresent.map(cat => (
                  <div key={cat} className="leg-item">
                    <div className="leg-box" style={{ background: CAT_STYLE[cat].bg, border:`1.5px solid ${CAT_STYLE[cat].border}` }} />
                    <span>{cat.charAt(0)+cat.slice(1).toLowerCase()}</span>
                    {catPrice[cat] && <span className="leg-price">₹{catPrice[cat].toFixed(0)}</span>}
                  </div>
                ))}
                <div className="leg-item">
                  <div className="leg-box" style={{ background:'var(--teal-bright)', border:'none' }} />
                  <span>Selected</span>
                </div>
                <div className="leg-item">
                  <div className="leg-box" style={{ background:'rgba(245,200,66,0.2)', border:'1.5px solid var(--gold-dim)' }} />
                  <span>Reserved</span>
                </div>
                <div className="leg-item">
                  <div className="leg-box" style={{ background:'rgba(30,40,55,0.7)', border:'1px solid rgba(255,255,255,0.06)' }} />
                  <span>Booked</span>
                </div>
              </div>
            </div>

            {/* Summary sidebar */}
            <div className="summary-col">
              <div className="summary-card card">
                <div className="summary-header">
                  <h3>Your Selection</h3>
                  {selectedIds.length > 0 && (
                    <span className="badge badge-teal">{selectedIds.length} seat{selectedIds.length > 1 ? 's' : ''}</span>
                  )}
                </div>

                {selectedSeats.length === 0 ? (
                  <div className="empty-selection">
                    <span style={{ fontSize:'2.5rem' }}>🪑</span>
                    <p>No seats selected</p>
                    <p style={{ fontSize:'0.75rem', color:'var(--text-muted)', marginTop:4 }}>
                      Click coloured seats on the map
                    </p>
                  </div>
                ) : (
                  <>
                    <div className="sel-seats-list">
                      {selectedSeats.map(s => (
                        <div key={s.id} className="sel-seat-row">
                          <span className="sel-code">{s.seatCode}</span>
                          <span className="sel-cat-tag">{s.category}</span>
                          <span className="sel-price">₹{s.price?.toFixed(0)}</span>
                          <button className="sel-rm" onClick={() => toggleSeat(s)} title="Remove">✕</button>
                        </div>
                      ))}
                    </div>

                    <div className="teal-line" />

                    <div className="price-table">
                      <div className="pt-row">
                        <span>Tickets ({selectedSeats.length})</span>
                        <span>₹{totalPrice.toFixed(2)}</span>
                      </div>
                      <div className="pt-row">
                        <span>Convenience fee (3%)</span>
                        <span>₹{convFee.toFixed(2)}</span>
                      </div>
                      <div className="pt-row pt-total">
                        <span>Total Payable</span>
                        <span>₹{finalPrice.toFixed(2)}</span>
                      </div>
                    </div>
                  </>
                )}

                <button
                  className="btn btn-primary"
                  style={{ width:'100%', justifyContent:'center', marginTop:20, padding:'14px' }}
                  onClick={handleProceed}
                  disabled={locking || selectedIds.length === 0}
                >
                  {locking
                    ? <><span className="spinner" style={{ width:18, height:18, borderWidth:2 }} />&nbsp;Reserving...</>
                    : selectedIds.length === 0 ? 'Select seats first' : `Continue to Pay ₹${finalPrice.toFixed(2)}`
                  }
                </button>

                <div className="secure-hint">🔒 Secured by 256-bit SSL</div>
              </div>
            </div>
          </div>
        )}

        {/* ─── STEP 2: PAYMENT ─── */}
        {step === STEP.PAYMENT && (
          <div className="payment-wrap">
            <div className="payment-topbar">
              <h2>Complete <span style={{ color:'var(--teal-bright)' }}>Payment</span></h2>
              <button className="btn btn-ghost" onClick={handleBack} style={{ fontSize:'0.82rem', padding:'8px 16px' }}>
                ← Change Seats
              </button>
            </div>

            {lockData && (
              <div style={{ marginBottom:20 }}>
                <SeatTimer expiresAt={lockData.lockExpiresAt} onExpire={() => { addToast('Reservation expired!', 'warning'); handleBack(); }} />
              </div>
            )}

            <div className="card" style={{ padding:'14px 18px', marginBottom:20, display:'flex', gap:12, flexWrap:'wrap', alignItems:'center' }}>
              <span style={{ fontSize:'0.8rem', color:'var(--text-muted)' }}>Seats:</span>
              {selectedSeats.map(s => <span key={s.id} className="badge badge-teal">{s.seatCode}</span>)}
            </div>

            <PaymentForm booking={booking} onPay={handlePayment} loading={paying} />
          </div>
        )}

        {/* ─── STEP 3: CONFIRMATION ─── */}
        {step === STEP.CONFIRM && confirmation && (
          <div className="confirm-wrap">
            <div className="confirm-box card">

              <div className="confirm-top">
                <div className="confirm-tick">✓</div>
                <h2>Booking <span style={{ color:'var(--teal-bright)' }}>Confirmed!</span></h2>
                <p style={{ color:'var(--text-muted)', marginTop:6 }}>Your tickets are ready. Enjoy the film! 🍿</p>
              </div>

              <div className="teal-line" style={{ margin:'24px 0' }} />

              <div className="e-ticket-card">
                <div className="etk-header">
                  <div>
                    <div className="etk-movie">{booking?.movieTitle}</div>
                    <div className="etk-venue">{booking?.theatreName} · {booking?.screenName}</div>
                  </div>
                  <span className="badge badge-teal" style={{ fontSize:'0.65rem' }}>E-TICKET</span>
                </div>
                <div className="etk-perforation">
                  <div className="perf-notch left" />
                  <div className="perf-dashes" />
                  <div className="perf-notch right" />
                </div>
                <div className="etk-details">
                  {[
                    ['Date', booking?.showDate],
                    ['Time', booking?.showTime?.substring(0,5)],
                    ['Seats', selectedSeats.map(s => s.seatCode).join(', ')],
                    ['Amount', `₹${confirmation.amountPaid?.toFixed(2)}`],
                  ].map(([k,v]) => (
                    <div key={k} className="etk-row">
                      <span className="etk-key">{k}</span>
                      <span className="etk-val" style={k === 'Amount' ? { color:'var(--teal-bright)', fontFamily:'var(--font-mono)' } : {}}>{v}</span>
                    </div>
                  ))}
                </div>
                <div className="etk-ref">
                  <span className="etk-ref-label">BOOKING ID</span>
                  <span className="etk-ref-val">{confirmation.bookingReference}</span>
                </div>
              </div>

              <div className="confirm-btns">
                <button className="btn btn-primary" onClick={() => navigate('/my-bookings')}>View My Tickets</button>
                <button className="btn btn-ghost"   onClick={() => navigate('/')}>Back to Home</button>
              </div>
            </div>
          </div>
        )}

      </div>
    </div>
  );
}
