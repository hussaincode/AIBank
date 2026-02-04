import React, { useMemo, useState } from 'react'
import { getJson } from '../services/api.js'
import { SERVICES } from '../services/catalog.js'

const SAMPLE = {
  payments: [
    { status: 'SUCCESS' },
    { status: 'SUCCESS' },
    { status: 'FAILED' },
    { status: 'PENDING' }
  ]
}

export default function Dashboard({ token, claims }) {
  const [payments, setPayments] = useState([])
  const [accounts, setAccounts] = useState([])
  const [loans, setLoans] = useState([])
  const [limits, setLimits] = useState([])
  const [summary, setSummary] = useState(null)
  const [searchQuery, setSearchQuery] = useState('')
  const [searchResults, setSearchResults] = useState(null)
  const [userIdFilter, setUserIdFilter] = useState('')
  const [accountIdFilter, setAccountIdFilter] = useState('')
  const [fromDate, setFromDate] = useState('')
  const [toDate, setToDate] = useState('')
  const [fromAccountId, setFromAccountId] = useState('1')
  const [message, setMessage] = useState('')

  const stats = useMemo(() => {
    const total = payments.length
    const success = payments.filter(p => p.status === 'SUCCESS').length
    const failed = payments.filter(p => p.status === 'FAILED').length
    const pending = payments.filter(p => p.status === 'PENDING').length
    const totalBalance = accounts.reduce((sum, a) => sum + Number(a.balance || 0), 0)
    const totalLoan = loans.reduce((sum, l) => sum + Number(l.principal || 0), 0)
    const totalDailyLimit = limits.reduce((sum, l) => sum + Number(l.dailyLimit || 0), 0)
    return { total, success, failed, pending, totalBalance, totalLoan, totalDailyLimit }
  }, [payments, accounts, loans, limits])

  const loadPayments = async () => {
    setMessage('')
    try {
      const res = await getJson(`/payments?fromAccountId=${fromAccountId}`, token)
      setPayments(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const loadSample = () => {
    setPayments(SAMPLE.payments)
  }

  const loadAccounts = async () => {
    try {
      const res = await getJson(`/accounts?userId=1`, token)
      setAccounts(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const loadLoans = async () => {
    try {
      const res = await getJson(`/loans?userId=1`, token)
      setLoans(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const loadLimits = async () => {
    try {
      const res = await getJson(`/limits?accountId=1`, token)
      setLimits(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const loadSummary = async () => {
    try {
      const res = await getJson(`/analytics/summary`, token)
      setSummary(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const runSearch = async () => {
    try {
      const params = new URLSearchParams({
        query: searchQuery || '',
        page: '1',
        size: '20'
      })
      if (userIdFilter) params.set('userId', userIdFilter)
      if (accountIdFilter) params.set('accountId', accountIdFilter)
      if (fromDate) params.set('fromDate', new Date(fromDate).toISOString())
      if (toDate) params.set('toDate', new Date(toDate).toISOString())
      const res = await getJson(`/analytics/search?${params.toString()}`, token)
      setSearchResults(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  return (
    <section className="panel">
      <div className="panel-head">
        <h2>Dashboard</h2>
        <div className="inline">
          <input value={fromAccountId} onChange={e => setFromAccountId(e.target.value)} />
          <button className="ghost" onClick={loadPayments}>Load Payments</button>
          <button className="ghost" onClick={loadAccounts}>Load Accounts</button>
          <button className="ghost" onClick={loadLoans}>Load Loans</button>
          <button className="ghost" onClick={loadLimits}>Load Limits</button>
          <button className="ghost" onClick={loadSummary}>Load Summary</button>
          <button className="ghost" onClick={loadSample}>Sample Data</button>
        </div>
      </div>

      <div className="stats-grid">
        <div className="stat-card">
          <span className="label">Total Balance</span>
          <span className="value">{summary ? Number(summary.totalBalance).toFixed(2) : stats.totalBalance.toFixed(2)}</span>
        </div>
        <div className="stat-card">
          <span className="label">Total Loans</span>
          <span className="value">{summary ? Number(summary.totalLoan).toFixed(2) : stats.totalLoan.toFixed(2)}</span>
        </div>
        <div className="stat-card">
          <span className="label">Daily Limits</span>
          <span className="value">{summary ? Number(summary.totalDailyLimit).toFixed(2) : stats.totalDailyLimit.toFixed(2)}</span>
        </div>
        <div className="stat-card">
          <span className="label">Payments</span>
          <span className="value">{stats.total}</span>
        </div>
        <div className="stat-card success">
          <span className="label">Success</span>
          <span className="value">{stats.success}</span>
        </div>
        <div className="stat-card warn">
          <span className="label">Pending</span>
          <span className="value">{stats.pending}</span>
        </div>
        <div className="stat-card danger">
          <span className="label">Failed</span>
          <span className="value">{stats.failed}</span>
        </div>
      </div>

      <div className="chart">
        <div className="bar">
          <span>Success</span>
          <div style={{ width: `${stats.total ? (stats.success / stats.total) * 100 : 0}%` }} />
        </div>
        <div className="bar warn">
          <span>Pending</span>
          <div style={{ width: `${stats.total ? (stats.pending / stats.total) * 100 : 0}%` }} />
        </div>
        <div className="bar danger">
          <span>Failed</span>
          <div style={{ width: `${stats.total ? (stats.failed / stats.total) * 100 : 0}%` }} />
        </div>
      </div>

      {claims && (
        <div className="claims">
          <h3>Token Claims</h3>
          <pre>{JSON.stringify(claims, null, 2)}</pre>
        </div>
      )}

      {claims?.role === "ADMIN" && (
      <div className="search-panel">
        <h3>Global Search</h3>
        <div className="inline">
          <input value={searchQuery} onChange={e => setSearchQuery(e.target.value)} placeholder="Search across services" />
          <button className="ghost" onClick={runSearch}>Search</button>
        </div>
        {searchResults && (
          <pre>{JSON.stringify(searchResults.results, null, 2)}</pre>
        )}
              <div className="filters">
          <input placeholder="userId" value={userIdFilter} onChange={e => setUserIdFilter(e.target.value)} />
          <input placeholder="accountId" value={accountIdFilter} onChange={e => setAccountIdFilter(e.target.value)} />
          <input type="date" value={fromDate} onChange={e => setFromDate(e.target.value)} />
          <input type="date" value={toDate} onChange={e => setToDate(e.target.value)} />
        </div>
        {searchResults && (
          <pre>{JSON.stringify(searchResults.results, null, 2)}</pre>
        )}
      </div>
      )}

      <div className="services-list">
        {SERVICES.map(s => (
          <div key={s.key} className="service-chip">{s.name}</div>
        ))}
      </div>

      {message && <div className="notice">{message}</div>}
    </section>
  )
}
