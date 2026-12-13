import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { api, ApiError, type Item } from '../api'
import { StatusBadge } from '../components/StatusBadge'

const conditionText: Record<Item['condition'], string> = {
  NEW: 'New',
  GOOD: 'Good',
  FAIR: 'Fair',
  WORN: 'Worn',
}

const lira = new Intl.NumberFormat('tr-TR', { style: 'currency', currency: 'TRY' })

/** US-04: item details; the Reserve button is disabled when the item is not available (T-04.3). */
export function ItemDetailsPage() {
  const { id } = useParams()
  const [item, setItem] = useState<Item | null>(null)
  const [error, setError] = useState<string | null>(null)
  const [note, setNote] = useState<string | null>(null)

  useEffect(() => {
    api.item(Number(id))
      .then(setItem)
      .catch((err) => setError(err instanceof ApiError && err.status === 404 ? 'This item does not exist.' : 'The item cannot be loaded'))
  }, [id])

  if (error) return <section className="card"><p className="notice error">{error}</p><Link to="/catalogue">‹ Back to the catalogue</Link></section>
  if (!item) return <p className="muted">Loading…</p>

  return (
    <section className="card details">
      <Link to="/catalogue" className="back">‹ Back to the catalogue</Link>
      <div className="details-head">
        <div>
          <span className="category">{item.category.name}</span>
          <h1>{item.name}</h1>
        </div>
        <StatusBadge status={item.status} />
      </div>
      {item.description && <p>{item.description}</p>}

      <dl className="facts">
        <dt>Condition</dt><dd>{conditionText[item.condition]}</dd>
        <dt>Deposit</dt><dd>{lira.format(item.depositAmount)}</dd>
        <dt>Branch</dt><dd>{item.branch.name}<br /><span className="muted">{item.branch.address}</span></dd>
        <dt>Opening hours</dt><dd>{item.branch.openingHours}</dd>
      </dl>

      <button disabled={!item.available}
        title={item.available ? undefined : 'This item cannot be reserved right now'}
        onClick={() => setNote('Reservations open in Sprint 2 (US-13).')}>
        Reserve
      </button>
      {!item.available && <p className="muted">This item is not available at the moment.</p>}
      {note && <p className="notice">{note}</p>}
    </section>
  )
}
