import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, ApiError, type DeskLoan, type ItemCondition } from '../api'
import { ConditionReportForm } from '../components/ConditionReportForm'
import { formatDate, today } from '../dates'

/** US-16: take an item back with a second condition report (T-16.3). */
export function ReturnPage() {
  const [loans, setLoans] = useState<DeskLoan[] | null>(null)
  const [selected, setSelected] = useState<number | null>(null)
  const [message, setMessage] = useState<string | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.deskLoans().then(setLoans).catch(() => setError('The loans cannot be loaded'))
  }, [])

  const takeBack = async (loan: DeskLoan, condition: ItemCondition, notes: string) => {
    setError(null)
    try {
      await api.returnLoan(loan.id, condition, notes)
      setLoans((list) => list?.filter((x) => x.id !== loan.id) ?? null)
      setSelected(null)
      setMessage(`${loan.itemName} is back from ${loan.memberName} and available again.`)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'The return could not be saved')
    }
  }

  return (
    <section>
      <Link to="/desk" className="back">‹ Back to the desk</Link>
      <h1>Return</h1>
      <p className="muted">Items of your branch that are on loan</p>
      {message && <p className="notice success" role="status">{message}</p>}
      {error && <p className="notice error" role="alert">{error}</p>}
      {loans?.length === 0 && <p className="notice">No items are on loan.</p>}
      <ul className="rows">
        {loans?.map((loan) => (
          <li key={loan.id} className="row">
            <div>
              <span className="item-name">{loan.itemName}</span>
              <p className="muted">{loan.memberName} · since {formatDate(loan.checkoutDate)} · due {formatDate(loan.dueDate)}</p>
            </div>
            {loan.dueDate < today() && <span className="badge badge-overdue">Overdue</span>}
            {selected === loan.id ? (
              <ConditionReportForm initialCondition={loan.itemCondition} submitLabel="Confirm return"
                onSubmit={(condition, notes) => takeBack(loan, condition, notes)} onCancel={() => setSelected(null)} />
            ) : (
              <button onClick={() => { setSelected(loan.id); setMessage(null); setError(null) }}>Take back</button>
            )}
          </li>
        ))}
      </ul>
    </section>
  )
}
