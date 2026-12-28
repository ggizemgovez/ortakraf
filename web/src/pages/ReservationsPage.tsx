import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, ApiError, type Reservation, type ReservationStatus } from '../api'
import { formatDate } from '../dates'

const labels: Record<ReservationStatus, string> = {
  PENDING: 'Pending',
  FULFILLED: 'Picked up',
  CANCELLED: 'Cancelled',
}

/** US-14: the member's reservations; a pending one can be cancelled (T-14.3). */
export function ReservationsPage() {
  const [reservations, setReservations] = useState<Reservation[] | null>(null)
  const [confirming, setConfirming] = useState<number | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.myReservations().then(setReservations).catch(() => setError('Your reservations cannot be loaded'))
  }, [])

  const cancel = async (id: number) => {
    setConfirming(null)
    setError(null)
    try {
      const updated = await api.cancelReservation(id)
      setReservations((list) => list?.map((r) => (r.id === id ? updated : r)) ?? null)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'The reservation could not be cancelled')
    }
  }

  return (
    <section>
      <h1>My reservations</h1>
      {error && <p className="notice error" role="alert">{error}</p>}
      {!reservations && !error && <p className="muted">Loading…</p>}
      {reservations?.length === 0 && (
        <p className="notice">You have no reservations. <Link to="/catalogue">Browse the catalogue</Link></p>
      )}
      <ul className="rows">
        {reservations?.map((r) => (
          <li key={r.id} className="row">
            <div>
              <Link to={`/items/${r.itemId}`} className="item-name">{r.itemName}</Link>
              <p className="muted">{formatDate(r.startDate)} – {formatDate(r.endDate)} · {r.branchName}</p>
            </div>
            <span className={`badge badge-${r.status.toLowerCase()}`}>{labels[r.status]}</span>
            {r.status === 'PENDING' && (confirming === r.id ? (
              <span className="row-actions">
                <button className="danger" onClick={() => cancel(r.id)}>Yes, cancel it</button>
                <button className="link" onClick={() => setConfirming(null)}>Keep it</button>
              </span>
            ) : (
              <button className="link" onClick={() => setConfirming(r.id)}>Cancel</button>
            ))}
          </li>
        ))}
      </ul>
    </section>
  )
}
