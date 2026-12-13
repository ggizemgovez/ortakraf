import { useEffect, useState, type FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { api, ApiError, type Branch } from '../api'

/** US-08: register with full name, phone, e-mail and home branch (T-08.4). */
export function RegisterPage() {
  const navigate = useNavigate()
  const [branches, setBranches] = useState<Branch[]>([])
  const [form, setForm] = useState({ fullName: '', phoneNumber: '', email: '', password: '', homeBranchId: '' })
  const [error, setError] = useState<string | null>(null)
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [busy, setBusy] = useState(false)

  useEffect(() => {
    api.branches().then(setBranches).catch(() => setError('The branch list cannot be loaded'))
  }, [])

  const set = (key: keyof typeof form) => (e: { target: { value: string } }) =>
    setForm({ ...form, [key]: e.target.value })

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true)
    setError(null)
    setFieldErrors({})
    try {
      await api.register({ ...form, homeBranchId: Number(form.homeBranchId) })
      navigate('/login', { state: { registered: form.email } })
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
        setFieldErrors(err.fields)
      } else {
        setError('The server cannot be reached')
      }
    } finally {
      setBusy(false)
    }
  }

  const fieldError = (name: string) => fieldErrors[name] && <span className="field-error">{fieldErrors[name]}</span>

  return (
    <section className="card narrow">
      <h1>Create an account</h1>
      <p className="muted">Borrow tools, camping gear and kitchen appliances from your neighbourhood branch.</p>
      <form onSubmit={submit} className="form">
        <label>
          Full name
          <input value={form.fullName} onChange={set('fullName')} required autoComplete="name" />
          {fieldError('fullName')}
        </label>
        <label>
          Phone number
          <input value={form.phoneNumber} onChange={set('phoneNumber')} required placeholder="+90 5xx xxx xx xx"
            autoComplete="tel" />
          {fieldError('phoneNumber')}
        </label>
        <label>
          E-mail
          <input type="email" value={form.email} onChange={set('email')} required autoComplete="email" />
          {fieldError('email')}
        </label>
        <label>
          Password <span className="muted">(at least 8 characters)</span>
          <input type="password" value={form.password} onChange={set('password')} required minLength={8}
            autoComplete="new-password" />
          {fieldError('password')}
        </label>
        <label>
          Home branch
          <select value={form.homeBranchId} onChange={set('homeBranchId')} required>
            <option value="" disabled>Choose your branch</option>
            {branches.map((b) => (
              <option key={b.id} value={b.id}>{b.name} – {b.district}</option>
            ))}
          </select>
          {fieldError('homeBranchId')}
        </label>
        {error && <p className="notice error" role="alert">{error}</p>}
        <button type="submit" disabled={busy}>{busy ? 'Creating…' : 'Create account'}</button>
      </form>
      <p className="muted">Already a member? <Link to="/login">Log in</Link></p>
    </section>
  )
}
