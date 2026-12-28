import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, ApiError, type DeskReservation, type ItemCondition } from '../api'
import { ConditionReportForm } from '../components/ConditionReportForm'
import { formatDate } from '../dates'

/** US-15: hand out a reserved item with a condition report (T-15.4). */
export function CheckoutPage() {
  const [reservations, setReservations] = useState<DeskReservation[] | null>(null)
  const [selected, setSelected] = useState<number | null>(null)
  const [message, setMessage] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.deskReservations().then(setReservations).catch(() => setError('The reservations cannot be loaded'))
  }, [])

  const checkout = async (r: DeskReservation, condition: ItemCondition, notes: string) => {
    setError(null)
    try {
      const loan = await api.checkout(r.id, condition, notes)
      setReservations((list) => list?.filter((x) => x.id !== r.id) ?? null)
      setSelected(null)
      setMessage(`${loan.itemName} is handed out to ${loan.memberName}. Due on ${formatDate(loan.dueDate)}.`)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'The checkout could not be saved')
    }
  }

  return (
    <section>
      <Link to="/desk" className="back">‹ Back to the desk</Link>
      <h1>Checkout</h1>
      <p className="muted">Pending reservations at your branch</p>
      {message && <p className="notice success" role="status">{message}</p>}
      {error && <p className="notice error" role="alert">{error}</p>}
      {reservations?.length === 0 && <p className="notice">No reservations are waiting for pick-up.</p>}
      <ul className="rows">
        {reservations?.map((r) => (
          <li key={r.id} className="row">
            <div>
              <span className="item-name">{r.itemName}</span>
              <p className="muted">{r.memberName} · {formatDate(r.startDate)} – {formatDate(r.endDate)}</p>
            </div>
            {selected !== r.id && (
              <>
                {!r.ready && <span className="muted small">not ready for pick-up today</span>}
                <button disabled={!r.ready} onClick={() => { setSelected(r.id); setMessage(null); setError(null) }}>Check out</button>
              </>
            )}
            {selected === r.id && (
              <ConditionReportForm initialCondition={r.itemCondition} submitLabel="Confirm checkout"
                onSubmit={(condition, notes) => checkout(r, condition, notes)} onCancel={() => setSelected(null)} />
            )}
          </li>
        ))}
      </ul>
    </section>
  )
}
