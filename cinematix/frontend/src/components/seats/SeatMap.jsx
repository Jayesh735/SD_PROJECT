import React, { useMemo } from 'react';
import './SeatMap.css';

const CATEGORY_ORDER = ['RECLINER', 'PREMIUM', 'EXECUTIVE', 'NORMAL'];
const CATEGORY_LABELS = {
  RECLINER:  { label: '👑 Recliner',  color: '#a855f7' },
  PREMIUM:   { label: '⭐ Premium',   color: '#3b82f6' },
  EXECUTIVE: { label: '◆ Executive', color: '#00d4c8' },
  NORMAL:    { label: '◻ Normal',    color: '#334466' },
};

export default function SeatMap({ seats, selectedIds, onSeatClick, sessionId }) {
  // Group seats by row
  const rows = useMemo(() => {
    const rowMap = {};
    seats.forEach(seat => {
      if (!rowMap[seat.rowLabel]) rowMap[seat.rowLabel] = [];
      rowMap[seat.rowLabel].push(seat);
    });
    // Sort each row by seat number
    Object.keys(rowMap).forEach(r => rowMap[r].sort((a, b) => a.seatNumber - b.seatNumber));
    return rowMap;
  }, [seats]);

  // Group seats by category for legend (ordered)
  const categoriesPresent = useMemo(() => {
    const cats = new Set(seats.map(s => s.category));
    return CATEGORY_ORDER.filter(c => cats.has(c));
  }, [seats]);

  // Prices per category
  const priceMap = useMemo(() => {
    const map = {};
    seats.forEach(s => {
      if (!map[s.category] && s.price) map[s.category] = s.price;
    });
    return map;
  }, [seats]);

  const getSeatClass = (seat) => {
    const classes = ['seat'];
    if (selectedIds.includes(seat.id)) {
      classes.push('seat-selected');
    } else if (seat.status === 'BOOKED') {
      classes.push('seat-booked');
    } else if (seat.status === 'LOCKED') {
      classes.push(seat.lockedByMe ? 'seat-mine' : 'seat-locked');
    } else {
      classes.push(`seat-${seat.category?.toLowerCase()}`);
    }
    return classes.join(' ');
  };

  const handleClick = (seat) => {
    if (seat.status === 'BOOKED') return;
    if (seat.status === 'LOCKED' && !seat.lockedByMe) return;
    onSeatClick(seat);
  };

  const sortedRows = Object.keys(rows).sort();

  return (
    <div className="seatmap-container">
      {/* Screen indicator */}
      <div className="screen-indicator">
        <div className="screen-curve">
          <span>SCREEN</span>
        </div>
      </div>

      {/* Seat grid */}
      <div className="seat-grid">
        {sortedRows.map(rowLabel => (
          <div key={rowLabel} className="seat-row">
            <span className="row-label">{rowLabel}</span>
            <div className="row-seats">
              {rows[rowLabel].map(seat => (
                <div
                  key={seat.id}
                  className={getSeatClass(seat)}
                  onClick={() => handleClick(seat)}
                  title={`${seat.seatCode} — ${seat.category} — ₹${seat.price?.toFixed(0) || ''}`}
                >
                  <span className="seat-num">{seat.seatNumber}</span>
                </div>
              ))}
            </div>
            <span className="row-label">{rowLabel}</span>
          </div>
        ))}
      </div>

      {/* Legend */}
      <div className="seat-legend">
        {categoriesPresent.map(cat => (
          <div key={cat} className="legend-item">
            <div className="legend-box" style={{ background: CATEGORY_LABELS[cat].color }} />
            <div className="legend-text">
              <span>{CATEGORY_LABELS[cat].label}</span>
              {priceMap[cat] && <span className="legend-price">₹{priceMap[cat].toFixed(0)}</span>}
            </div>
          </div>
        ))}
        <div className="legend-item">
          <div className="legend-box selected-box" />
          <span className="legend-text">Selected</span>
        </div>
        <div className="legend-item">
          <div className="legend-box" style={{ background: '#f5c842', opacity: 0.8 }} />
          <span className="legend-text">Locked (others)</span>
        </div>
        <div className="legend-item">
          <div className="legend-box booked-box" />
          <span className="legend-text">Booked</span>
        </div>
      </div>
    </div>
  );
}
