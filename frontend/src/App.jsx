import React, { useMemo, useState } from 'react'
import Header from './components/Header.jsx'
import Dashboard from './components/Dashboard.jsx'
import AuthPanel from './components/AuthPanel.jsx'
import ServicePanel from './components/ServicePanel.jsx'
import PaymentsPanel from './components/PaymentsPanel.jsx'
import { SERVICES } from './services/catalog.js'
import { useToken, decodeToken } from './services/token.js'

export default function App() {
  const { token, setToken, clearToken } = useToken()
  const claims = decodeToken(token)
  const [active, setActive] = useState('overview')
  const panels = useMemo(() => SERVICES, [])

  return (
    <div className="app">
      <Header token={token} role={claims?.role} onClear={clearToken} active={active} onSelect={setActive} />

      <main className="content">
        {active === 'overview' && (
          <Dashboard token={token} claims={claims} />

          <section className="hero">
            <div className="hero-card">
              <h1>AI Bank</h1>
              <p>Unified UI for all backend services. Log in, then manage accounts, payments, KYC, loans, cards, limits, audit, reports, and fraud.</p>
              <div className="hero-actions">
                <button className="primary" onClick={() => setActive('auth')}>Go to Auth</button>
                <button className="ghost" onClick={() => setActive('payments')}>Go to Payments</button>
              </div>
            </div>
            <div className="hero-side">
              <div className="stat">
                <span className="label">Services</span>
                <span className="value">11</span>
              </div>
              <div className="stat">
                <span className="label">Auth</span>
                <span className="value">JWT</span>
              </div>
              <div className="stat">
                <span className="label">Database</span>
                <span className="value">PostgreSQL</span>
              </div>
              <div className="stat">
                <span className="label">Deploy</span>
                <span className="value">K8s</span>
              </div>
            </div>
          </section>
        )}

        {active === 'auth' && (
          <AuthPanel token={token} onToken={setToken} />
        )}

        {active === 'payments' && (
          <PaymentsPanel token={token} role={claims?.role} />
        )}

        {active !== 'overview' && active !== 'auth' && active !== 'payments' && (
          <ServicePanel service={panels.find(s => s.key === active)} token={token} role={claims?.role} />
        )}
      </main>
    </div>
  )
}
