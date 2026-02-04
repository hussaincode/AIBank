import React, { useState } from 'react'
import { getJson, postJson } from '../services/api.js'

export default function PaymentsPanel({ token }) {
  const [fromAccountId, setFromAccountId] = useState('1')
  const [toAccountId, setToAccountId] = useState('2')
  const [amount, setAmount] = useState('50')
  const [fromFilter, setFromFilter] = useState('1')
  const [items, setItems] = useState([])
  const [query, setQuery] = useState('')
  const [page, setPage] = useState(1)
  const [pageSize, setPageSize] = useState(5)
  const [message, setMessage] = useState('')

  const create = async () => {
    setMessage('')
    try {
      const res = await postJson('/payments', { fromAccountId, toAccountId, amount }, token)
      setMessage(`Transfer ${res.id} created. Saga will process.`)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const auditExport = async (format) => {
    try {
      await postJson(`/analytics/audit`, { action: "EXPORT", resourceType: "UI", resourceId: format }, token)
    } catch (e) {
    }
  }

  const exportCsv = (rows) => {
    if (!rows.length) return
    const headers = Object.keys(rows[0])
    const csv = [headers.join(',')]
      .concat(rows.map(r => headers.map(h => JSON.stringify(r[h] ?? "")).join(',')))
      .join("\n")
    const blob = new Blob([csv], { type: "text/csv" })
    const url = URL.createObjectURL(blob)
    const a = document.createElement("a")
    a.href = url
    a.download = "export.csv"
    a.click()
    URL.revokeObjectURL(url)
    auditExport("csv")
  }

  const exportJson = (rows) => {
    const blob = new Blob([JSON.stringify(rows, null, 2)], { type: "application/json" })
    const url = URL.createObjectURL(blob)
    const a = document.createElement("a")
    a.href = url
    a.download = "export.json"
    a.click()
    URL.revokeObjectURL(url)
    auditExport("json")
  }

  const list = async () => {
    setMessage('')
    try {
      const res = await getJson(`/payments?fromAccountId=${fromFilter}`, token)
      setItems(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const filtered = items.filter(item => {
    if (!query) return true
    return JSON.stringify(item).toLowerCase().includes(query.toLowerCase())
  })
  const pages = Math.max(1, Math.ceil(filtered.length / pageSize))
  const slice = filtered.slice((page - 1) * pageSize, page * pageSize)

  return (
    <section className="panel">
      <h2>Payments Service</h2>
      <div className="grid">
        <label>fromAccountId<input value={fromAccountId} onChange={e => setFromAccountId(e.target.value)} /></label>
        <label>toAccountId<input value={toAccountId} onChange={e => setToAccountId(e.target.value)} /></label>
        <label>amount<input value={amount} onChange={e => setAmount(e.target.value)} /></label>
      </div>
      <div className="actions">
        <button className="primary" onClick={create}>Create Transfer</button>
        <div className="inline">
          <input value={fromFilter} onChange={e => setFromFilter(e.target.value)} />
          <button className="ghost" onClick={list}>List by fromAccountId</button>
        </div>
      </div>

      <div className="actions">
        <div className="inline">
          <input placeholder="Search" value={query} onChange={e => setQuery(e.target.value)} />
          <select value={pageSize} onChange={e => setPageSize(Number(e.target.value))}>
            <option value={5}>5</option>
            <option value={10}>10</option>
            <option value={20}>20</option>
          </select>
          {role === "ADMIN" && (
          <>
          <button className="ghost" onClick={() => exportCsv(filtered)}>Export CSV</button>
          <button className="ghost" onClick={() => exportJson(filtered)}>Export JSON</button>
          </>
          )}
        </div>
      </div>
      {message && <div className="notice">{message}</div>}
      <div className="table">
        <div className="row header">
          <span>id</span>
          <span>fromAccountId</span>
          <span>toAccountId</span>
          <span>amount</span>
          <span>status</span>
          <span>createdAt</span>
        </div>
        {slice.map(item => (
          <div className="row" key={item.id}>
            <span>{item.id}</span>
            <span>{item.fromAccountId}</span>
            <span>{item.toAccountId}</span>
            <span>{item.amount}</span>
            <span>{item.status}</span>
            <span>{item.createdAt}</span>
          </div>
        ))}
      </div>

      <div className="pagination">
        <button className="ghost" onClick={() => setPage(Math.max(1, page - 1))}>Prev</button>
        <span>Page {page} / {pages}</span>
        <button className="ghost" onClick={() => setPage(Math.min(pages, page + 1))}>Next</button>
      </div>
    </section>
  )
}
