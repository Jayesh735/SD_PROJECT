import React, { useState } from 'react';
import './PaymentForm.css';

const METHODS = [
  { id: 'UPI',        label: 'UPI',          icon: '⚡', desc: 'GPay, PhonePe, Paytm' },
  { id: 'CREDIT_CARD',label: 'Credit Card',  icon: '💳', desc: 'Visa, Mastercard, Amex' },
  { id: 'DEBIT_CARD', label: 'Debit Card',   icon: '🏦', desc: 'All major banks' },
  { id: 'NET_BANKING',label: 'Net Banking',  icon: '🌐', desc: 'SBI, HDFC, ICICI & more' },
];

export default function PaymentForm({ booking, onPay, loading }) {
  const [method, setMethod] = useState('UPI');
  const [fields, setFields] = useState({
    upiId: '', cardNumber: '', cvv: '', expiryMonth: '', expiryYear: '', cardHolderName: ''
  });

  const set = (k, v) => setFields(p => ({ ...p, [k]: v }));

  const handleSubmit = () => {
    onPay({ paymentMethod: method, ...fields });
  };

  return (
    <div className="payment-form">
      {/* Order summary */}
      <div className="order-summary">
        <h3 className="summary-title">Order Summary</h3>
        <div className="summary-row">
          <span>Tickets ({booking?.seatCodes?.length || 0}x)</span>
          <span>₹{booking?.totalAmount?.toFixed(2)}</span>
        </div>
        <div className="summary-row">
          <span>Convenience Fee</span>
          <span>₹{booking?.convenienceFee?.toFixed(2)}</span>
        </div>
        <div className="teal-line" />
        <div className="summary-row total">
          <span>Total Amount</span>
          <span className="total-amount">₹{booking?.finalAmount?.toFixed(2)}</span>
        </div>
      </div>

      {/* Method selector */}
      <div className="method-selector">
        {METHODS.map(m => (
          <div
            key={m.id}
            className={`method-option ${method === m.id ? 'active' : ''}`}
            onClick={() => setMethod(m.id)}
          >
            <span className="method-icon">{m.icon}</span>
            <div>
              <div className="method-label">{m.label}</div>
              <div className="method-desc">{m.desc}</div>
            </div>
            {method === m.id && <span className="method-check">✓</span>}
          </div>
        ))}
      </div>

      {/* Dynamic fields */}
      <div className="payment-fields">
        {method === 'UPI' && (
          <div>
            <label className="field-label">UPI ID</label>
            <input
              placeholder="yourname@okicici"
              value={fields.upiId}
              onChange={e => set('upiId', e.target.value)}
            />
            <p className="field-hint">Enter your UPI ID (VPA) linked to your bank</p>
          </div>
        )}

        {(method === 'CREDIT_CARD' || method === 'DEBIT_CARD') && (
          <div className="card-fields">
            <div>
              <label className="field-label">Card Number</label>
              <input
                placeholder="1234 5678 9012 3456"
                maxLength={19}
                value={fields.cardNumber}
                onChange={e => set('cardNumber', e.target.value.replace(/\D/g, '').slice(0, 16))}
              />
            </div>
            <div>
              <label className="field-label">Card Holder Name</label>
              <input
                placeholder="As on card"
                value={fields.cardHolderName}
                onChange={e => set('cardHolderName', e.target.value)}
              />
            </div>
            <div className="card-row2">
              <div>
                <label className="field-label">Expiry Month</label>
                <input placeholder="MM" maxLength={2} value={fields.expiryMonth}
                  onChange={e => set('expiryMonth', e.target.value)} />
              </div>
              <div>
                <label className="field-label">Expiry Year</label>
                <input placeholder="YY" maxLength={2} value={fields.expiryYear}
                  onChange={e => set('expiryYear', e.target.value)} />
              </div>
              <div>
                <label className="field-label">CVV</label>
                <input placeholder="•••" maxLength={3} type="password" value={fields.cvv}
                  onChange={e => set('cvv', e.target.value)} />
              </div>
            </div>
          </div>
        )}

        {method === 'NET_BANKING' && (
          <div>
            <label className="field-label">Select Bank</label>
            <select value={fields.bankCode} onChange={e => set('bankCode', e.target.value)}>
              <option value="">-- Choose Bank --</option>
              <option value="SBI">State Bank of India</option>
              <option value="HDFC">HDFC Bank</option>
              <option value="ICICI">ICICI Bank</option>
              <option value="AXIS">Axis Bank</option>
              <option value="KOTAK">Kotak Mahindra Bank</option>
            </select>
          </div>
        )}
      </div>

      {/* Pay button */}
      <button
        className="btn btn-gold pay-btn"
        onClick={handleSubmit}
        disabled={loading}
        style={{ width: '100%', justifyContent: 'center', fontSize: '1rem', padding: '16px' }}
      >
        {loading ? (
          <><span className="spinner" style={{width:20,height:20,borderWidth:2}} /> Processing...</>
        ) : (
          <>🔒 Pay ₹{booking?.finalAmount?.toFixed(2)}</>
        )}
      </button>

      <p className="secure-note">🛡️ 256-bit SSL encrypted payment. Your data is safe.</p>
    </div>
  );
}
