import { useState, type FormEvent } from 'react'
import type { ItemCondition } from '../api'
import { conditionText } from '../conditions'

interface Props {
  initialCondition: ItemCondition
  submitLabel: string
  onSubmit: (condition: ItemCondition, notes: string) => Promise<void>
  onCancel: () => void
}

/** The condition report an employee writes at checkout (US-15) and at return (US-16). */
export function ConditionReportForm({ initialCondition, submitLabel, onSubmit, onCancel }: Props) {
  const [condition, setCondition] = useState(initialCondition)
  const [notes, setNotes] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true)
    await onSubmit(condition, notes)
    setBusy(false)
  }

  return (
    <form className="form report" onSubmit={submit}>
      <label>
        Condition of the item
        <select value={condition} onChange={(e) => setCondition(e.target.value as ItemCondition)}>
          {Object.entries(conditionText).map(([value, text]) => <option key={value} value={value}>{text}</option>)}
        </select>
      </label>
      <label>
        Notes
        <textarea rows={2} maxLength={500} value={notes} onChange={(e) => setNotes(e.target.value)}
          placeholder="Missing parts, scratches…" />
      </label>
      <span className="row-actions">
        <button type="submit" disabled={busy}>{submitLabel}</button>
        <button type="button" className="link" onClick={onCancel}>Back</button>
      </span>
    </form>
  )
}
