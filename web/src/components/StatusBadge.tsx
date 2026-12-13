import type { ItemStatus } from '../api'

const labels: Record<ItemStatus, string> = {
  AVAILABLE: 'Available',
  ON_LOAN: 'On loan',
  RETIRED: 'Retired',
}

export function StatusBadge({ status }: { status: ItemStatus }) {
  return <span className={`badge badge-${status.toLowerCase()}`}>{labels[status]}</span>
}
