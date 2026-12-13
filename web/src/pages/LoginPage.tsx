import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router'
import { ApiError } from '../api'
import { homePath, useAuth } from '../auth'

/** US-09 / US-10: one login form for members and employees (T-09.4). */
export function LoginPage() {
  const { session, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const justRegistered = (location.state as { registered?: string } | null)?.registered
  const [email, setEmail] = useState(justRegistered ?? '')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  if (session) return <Navigate to={homePath(session.role)} replace />

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      const s = await login(email, password)
      navigate(homePath(s.role), { replace: true })
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'The server cannot be reached')
    } finally {
      setBusy(false)
    }
  }

  return (
    <section className="card narrow">
      <h1>Log in</h1>
      {justRegistered && <p className="notice success">Your account was created. You can log in now.</p>}
      <form onSubmit={submit} className="form">
        <label>
          E-mail
          <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="email" />
        </label>
        <label>
          Password
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} required
            autoComplete="current-password" />
        </label>
        {error && <p className="notice error" role="alert">{error}</p>}
        <button type="submit" disabled={busy}>{busy ? 'Logging in…' : 'Log in'}</button>
      </form>
      <p className="muted">New to OrtakRaf? <Link to="/register">Create an account</Link></p>
    </section>
  )
}
