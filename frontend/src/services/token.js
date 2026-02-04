import { useEffect, useState } from 'react'

const KEY = 'bank.jwt'

export function useToken() {
  const [token, setTokenState] = useState('')

  useEffect(() => {
    const stored = localStorage.getItem(KEY)
    if (stored) setTokenState(stored)
  }, [])

  const setToken = (val) => {
    setTokenState(val)
    if (val) localStorage.setItem(KEY, val)
  }

  const clearToken = () => {
    setTokenState('')
    localStorage.removeItem(KEY)
  }

  return { token, setToken, clearToken }
}
export function decodeToken(token) {
  if (!token) return null
  try {
    const payload = token.split('.')[1]
    const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'))
    return JSON.parse(json)
  } catch (e) {
    return null
  }
}
