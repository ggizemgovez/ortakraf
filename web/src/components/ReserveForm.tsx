import { useState, type FormEvent } from 'react'
import { api, ApiError, type Item, type Reservation } from '../api'
import { formatDate, today } from '../dates'

/** US-13: reserve an available item for a date range (T-13.4). */
export function ReserveForm({ item }: { item: Item }) {
  const [startDate, setStartDate] = useState('')
  const [endDate, setEndDate] = useState('')
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [done, setDone] = useState<Reservation | null>(null)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setDone(null)
    if (endDate < startDate) {
      setError('The end date cannot be before the start date')
      return
    }
    setBusy(true)
    setError(null)
    try {
      setDone(await api.reserve(item.id, startDate, endDate))
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'The reservation could not be saved')
    } finally {
      setBusy(false)
    }
  }

  return (
    <form className="form reserve" onSubmit={submit}>
      <div className="date-range">
        <label>
          From
          <input type="date" required min={today()} value={startDate} onChange={(e) => setStartDate(e.target.value)} />
        </label>
        <label>
          To
          <input type="date" required value={endDate} onChange={(e) => setEndDate(e.target.value)} />
        </label>
      </div>
      <button type="submit" disabled={busy || !item.available}>{busy ? 'Reserving…' : 'Reserve'}</button>
      {error && <p className="notice error" role="alert">{error}</p>}
      {done && (
        <p className="notice success" role="status">
          Reserved from {formatDate(done.startDate)} to {formatDate(done.endDate)}. Pick it up at {done.branchName}.
        </p>
      )}
    </form>
  )
}
