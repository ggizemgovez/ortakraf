import { useEffect, useState } from 'react'
import { Link } from 'react-router'
import { api, type MyLoan } from '../api'
import { formatDate } from '../dates'

const days = (n: number) => `${n} day${n === 1 ? '' : 's'}`

function timeLeft({ daysLeft, overdue }: MyLoan) {
  if (overdue) return `Overdue by ${days(-daysLeft)}`
  return daysLeft === 0 ? 'Due today' : `${days(daysLeft)} left`
}

/** US-17: the member's active loans; an overdue loan is shown in red (T-17.3). */
export function LoansPage() {
  const [loans, setLoans] = useState<MyLoan[] | null>(null)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    api.myLoans().then(setLoans).catch(() => setError('Your loans cannot be loaded'))
  }, [])

  return (
    <section>
      <h1>My loans</h1>
      {error && <p className="notice error" role="alert">{error}</p>}
      {!loans && !error && <p className="muted">Loading…</p>}
      {loans?.length === 0 && <p className="notice">You have no items on loan.</p>}
      <ul className="rows">
        {loans?.map((loan) => (
          <li key={loan.id} className={loan.overdue ? 'row overdue' : 'row'}>
            <div>
              <Link to={`/items/${loan.itemId}`} className="item-name">{loan.itemName}</Link>
              <p className="muted">Return to {loan.branchName} · since {formatDate(loan.checkoutDate)}</p>
            </div>
            <span className="due">Due {formatDate(loan.dueDate)}</span>
            <span className={`badge ${loan.overdue ? 'badge-overdue' : 'badge-fulfilled'}`}>{timeLeft(loan)}</span>
          </li>
        ))}
      </ul>
    </section>
  )
}
