import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router'
import { api, type DeskMenu } from '../api'

/** US-10: the branch desk for employees (T-10.3). It leads to checkout (US-15) and return (US-16). */
export function DeskPage() {
  const navigate = useNavigate()
  const [menu, setMenu] = useState<DeskMenu | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.deskMenu().then(setMenu).catch(() => setError('The desk menu cannot be loaded'))
  }, [])

  if (error) return <p className="notice error">{error}</p>
  if (!menu) return <p className="muted">Loading…</p>

  return (
    <section>
      <h1>Branch desk</h1>
      <p className="muted">{menu.employeeName} · {menu.branchName}</p>
      <div className="desk">
        {menu.actions.map((a) => (
          <button key={a.id} className="desk-action" disabled={!a.enabled}
            onClick={() => navigate(`/desk/${a.id}`)}>
            <span className="desk-label">{a.label}</span>
            <span className="small">{a.id === 'checkout' ? 'Hand out a reserved item' : 'Take an item back'}</span>
          </button>
        ))}
      </div>
    </section>
  )
}
