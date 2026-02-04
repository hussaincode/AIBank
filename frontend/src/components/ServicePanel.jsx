import React, { useState } from 'react'
import { getJson, postJson, putJson, deleteRequest } from '../services/api.js'

export default function ServicePanel({ service, token, role }) {
  const [form, setForm] = useState(() => Object.fromEntries(service.fields.map(f => [f, ''])))
  const [listField, setListField] = useState('')
  const [items, setItems] = useState([])
  const [page, setPage] = useState(1)
  const [pageSize, setPageSize] = useState(5)
  const [query, setQuery] = useState('')
  const [message, setMessage] = useState('')
  const [detailId, setDetailId] = useState('')
  const [detail, setDetail] = useState(null)

  if (!service) return null
  const canAdmin = role === "ADMIN"

  const onChange = (key, value) => {
    setForm(prev => ({ ...prev, [key]: value }))
  }

  const create = async () => {
    setMessage('')
    try {
      const payload = { ...form }
      Object.keys(payload).forEach(k => {
        if (payload[k] === '') delete payload[k]
      })
      const res = await postJson(service.basePath, payload, token)
      setMessage(`Created with id ${res.id}`)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const getOne = async () => {
    setMessage('')
    try {
      const res = await getJson(`${service.basePath}/${detailId}`, token)
      setDetail(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const update = async () => {
    setMessage('')
    try {
      const payload = { ...form }
      Object.keys(payload).forEach(k => {
        if (payload[k] === '') delete payload[k]
      })
      const res = await putJson(`${service.basePath}/${detailId}`, payload, token)
      setMessage(`Updated ${res.id}`)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const remove = async () => {
    setMessage('')
    try {
      await deleteRequest(`${service.basePath}/${detailId}`, token)
      setMessage(`Deleted ${detailId}`)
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
      const res = await getJson(`${service.basePath}?${service.listField}=${listField}`, token)
      setItems(res)
    } catch (e) {
      setMessage(e.message)
    }
  }

  const filtered = items.filter(item => {
    if (!query) return true
    const val = JSON.stringify(item).toLowerCase()
    return val.includes(query.toLowerCase())
  })
  const pages = Math.max(1, Math.ceil(filtered.length / pageSize))
  const slice = filtered.slice((page - 1) * pageSize, page * pageSize)

  return (
    <section className="panel">
      <h2>{service.name} Service</h2>
      <div className="grid">
        {service.fields.map(field => (
          <label key={field}>
            {field}
            <input value={form[field]} onChange={e => onChange(field, e.target.value)} />
          </label>
        ))}
      </div>
      <div className="actions">
        <button className="primary" onClick={create}>Create</button>
        <div className="inline">
          <input
            placeholder={`Filter by ${service.listField}`}
            value={listField}
            onChange={e => setListField(e.target.value)}
          />
          <button className="ghost" onClick={list}>List</button>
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

      <div className="actions">
        <div className="inline">
          <input
            placeholder="Get / Update / Delete by id"
            value={detailId}
            onChange={e => setDetailId(e.target.value)}
          />
          <button className="ghost" onClick={getOne}>Get</button>
          <button className="ghost" onClick={update} disabled={!canAdmin}>Update</button>
          <button className="ghost" onClick={remove} disabled={!canAdmin}>Delete</button>
        </div>
      </div>
      {message && <div className="notice">{message}</div>}
      {detail && (
        <div className="detail">
          <h3>Detail</h3>
          <pre>{JSON.stringify(detail, null, 2)}</pre>
        </div>
      )}

      {canAdmin && (
        <div className="danger">
          <h3>Danger Zone</h3>
          <p>Delete is irreversible.</p>
          <button className="danger" onClick={async () => {
            if (!detailId) return
            if (!confirm(`Delete ${service.name} ${detailId}?`)) return
            await remove()
          }}>Delete {service.name}</button>
        </div>
      )}
      <div className="table">
        <div className="row header">
          <span>id</span>
          {service.fields.map(f => <span key={f}>{f}</span>)}
          <span>createdAt</span>
        </div>
        {slice.map(item => (
          <div className="row" key={item.id}>
            <span>{item.id}</span>
            {service.fields.map(f => <span key={f}>{String(item[f] ?? '')}</span>)}
            <span>{item.createdAt || ''}</span>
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
