import React from 'react'
import { SERVICES } from '../services/catalog.js'

export default function Header({ token, onClear, active, onSelect, role }) {
  return (
    <header className="header">
      <div className="brand">
        <div className="logo">B</div>
        <div>
          <div className="title">AI Bank</div>
          <div className="subtitle">Admin + Ops</div>
        </div>
      </div>

      <nav className="nav">
        <button className={active === 'overview' ? 'active' : ''} onClick={() => onSelect('overview')}>Overview</button>
        <button className={active === 'auth' ? 'active' : ''} onClick={() => onSelect('auth')}>Auth</button>
        <button className={active === 'payments' ? 'active' : ''} onClick={() => onSelect('payments')}>Payments</button>
        {SERVICES.filter(s => !['payments'].includes(s.key)).map(s => (
          <button key={s.key} className={active === s.key ? 'active' : ''} onClick={() => onSelect(s.key)}>
            {s.name}
          </button>
        ))}
      </nav>

      <div className="token">
        <span className={token ? 'dot ok' : 'dot'}></span>
        <span className="label">JWT</span>
        <span className="pill tiny">{role || "GUEST"}</span>
        <button className="ghost" onClick={onClear}>Clear</button>
      </div>
    </header>
  )
}
