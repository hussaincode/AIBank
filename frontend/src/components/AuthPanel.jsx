import React, { useState } from 'react'
import { postJson } from '../services/api.js'

export default function AuthPanel({ token, onToken }) {
  const [email, setEmail] = useState('demo@bank.com')
  const [password, setPassword] = useState('pass123')
  const [role, setRole] = useState('USER')
  const [message, setMessage] = useState('')

  const register = async () => {
    setMessage('')
    try {
      await postJson('/auth/register', { email, passwordHash: password, role })
      setMessage('Registered. Now login.')
    } catch (e) {
      setMessage(e.message)
    }
  }

  const login = async () => {
    setMessage('')
    try {
      const res = await postJson('/auth/login', { email, password })
      onToken(res.token)
      setMessage('Login successful.')
    } catch (e) {
      setMessage(e.message)
    }
  }

  return (
    <section className="panel">
      <h2>Auth Service</h2>
      <div className="grid">
        <label>Email<input value={email} onChange={e => setEmail(e.target.value)} /></label>
        <label>Password<input type="password" value={password} onChange={e => setPassword(e.target.value)} /></label>
        <label>Role<input value={role} onChange={e => setRole(e.target.value)} /></label>
      </div>
      <div className="actions">
        <button className="primary" onClick={register}>Register</button>
        <button className="ghost" onClick={login}>Login</button>
      </div>
      {token && <div className="pill">Token stored in localStorage</div>}
      {message && <div className="notice">{message}</div>}
    </section>
  )
}
