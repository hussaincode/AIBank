const DEFAULT_BASE = 'http://localhost:8081'

export function apiBase() {
  return import.meta.env.VITE_API_BASE || DEFAULT_BASE
}

export function authHeaders(token) {
  return token ? { Authorization: `Bearer ${token}` } : {}
}

export async function getJson(path, token) {
  const res = await fetch(`${apiBase()}${path}`, {
    headers: {
      'Content-Type': 'application/json',
      ...authHeaders(token)
    }
  })
  if (!res.ok) throw new Error(await res.text())
  return res.json()
}

export async function postJson(path, body, token) {
  const res = await fetch(`${apiBase()}${path}`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      ...authHeaders(token)
    },
    body: JSON.stringify(body)
  })
  if (!res.ok) throw new Error(await res.text())
  return res.json()
}
export async function putJson(path, body, token) {
  const res = await fetch(`${apiBase()}${path}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      ...authHeaders(token)
    },
    body: JSON.stringify(body)
  })
  if (!res.ok) throw new Error(await res.text())
  return res.json()
}

export async function deleteRequest(path, token) {
  const res = await fetch(`${apiBase()}${path}`, {
    method: 'DELETE',
    headers: {
      ...authHeaders(token)
    }
  })
  if (!res.ok) throw new Error(await res.text())
  return true
}
