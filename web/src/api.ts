// Typed client for the OrtakRaf REST API (T-00.4). The login token is sent with every request.

export type Role = 'MEMBER' | 'EMPLOYEE'
export type ItemStatus = 'AVAILABLE' | 'ON_LOAN' | 'RETIRED'
export type ItemCondition = 'NEW' | 'GOOD' | 'FAIR' | 'WORN'

export interface Branch {
  id: number
  name: string
  address: string
  district: string
  openingHours: string
  municipality?: string
}

export interface Category {
  id: number
  name: string
}

export interface Item {
  id: number
  name: string
  description: string | null
  condition: ItemCondition
  depositAmount: number
  status: ItemStatus
  available: boolean
  category: Category
  branch: Branch
}

export interface Page<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface Session {
  token: string
  role: Role
  fullName: string
  branchId: number
  branchName: string
}

export interface RegisterData {
  fullName: string
  phoneNumber: string
  email: string
  password: string
  homeBranchId: number
}

export interface Member {
  id: number
  fullName: string
  email: string
  trustScore: number
  identityVerified: boolean
  homeBranchName: string
}

export type ReservationStatus = 'PENDING' | 'FULFILLED' | 'CANCELLED'

export interface Reservation {
  id: number
  itemId: number
  itemName: string
  branchName: string
  startDate: string
  endDate: string
  status: ReservationStatus
}

/** A pending reservation at the branch desk; ready = it can be picked up today. */
export interface DeskReservation {
  id: number
  memberName: string
  itemName: string
  itemCondition: ItemCondition
  startDate: string
  endDate: string
  ready: boolean
}

export interface DeskLoan {
  id: number
  memberName: string
  itemName: string
  itemCondition: ItemCondition
  checkoutDate: string
  dueDate: string
  returnDate: string | null
  status: 'ACTIVE' | 'RETURNED'
}

/** daysLeft is negative when the due date has passed. */
export interface MyLoan {
  id: number
  itemId: number
  itemName: string
  branchName: string
  checkoutDate: string
  dueDate: string
  daysLeft: number
  overdue: boolean
}

export interface DeskMenu {
  employeeName: string
  branchName: string
  actions: { id: string; label: string; enabled: boolean }[]
}

/** An error answer of the API (RFC 9457 problem detail). */
export class ApiError extends Error {
  readonly status: number
  readonly fields: Record<string, string>

  constructor(status: number, message: string, fields: Record<string, string> = {}) {
    super(message)
    this.status = status
    this.fields = fields
  }
}

const SESSION_KEY = 'ortakraf.session'

export function loadSession(): Session | null {
  const raw = localStorage.getItem(SESSION_KEY)
  return raw ? (JSON.parse(raw) as Session) : null
}

export function saveSession(session: Session | null) {
  if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session))
  else localStorage.removeItem(SESSION_KEY)
}

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const headers = new Headers(init.headers)
  if (init.body) headers.set('Content-Type', 'application/json')
  const session = loadSession()
  if (session) headers.set('Authorization', `Bearer ${session.token}`)

  const response = await fetch(path, { ...init, headers })
  if (!response.ok) {
    let message = response.statusText
    let fields: Record<string, string> = {}
    try {
      const problem = await response.json()
      message = problem.detail ?? message
      fields = problem.fields ?? {}
    } catch {
      // no JSON body
    }
    if (response.status === 401 && session) {
      saveSession(null) // the token expired or is no longer valid
    }
    throw new ApiError(response.status, message, fields)
  }
  return (await response.json()) as T
}

export const api = {
  branches: () => request<Branch[]>('/api/branches'),
  register: (data: RegisterData) =>
    request<Member>('/api/auth/register', { method: 'POST', body: JSON.stringify(data) }),
  login: (email: string, password: string) =>
    request<Session>('/api/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  categories: () => request<Category[]>('/api/categories'),
  items: (params: { categoryId?: number; q?: string; page?: number }) => {
    const query = new URLSearchParams()
    if (params.categoryId) query.set('categoryId', String(params.categoryId))
    if (params.q) query.set('q', params.q)
    query.set('page', String(params.page ?? 0))
    return request<Page<Item>>(`/api/items?${query}`)
  },
  item: (id: number) => request<Item>(`/api/items/${id}`),
  reserve: (itemId: number, startDate: string, endDate: string) =>
    request<Reservation>('/api/reservations', { method: 'POST', body: JSON.stringify({ itemId, startDate, endDate }) }),
  myReservations: () => request<Reservation[]>('/api/reservations'),
  cancelReservation: (id: number) => request<Reservation>(`/api/reservations/${id}/cancel`, { method: 'POST' }),
  myLoans: () => request<MyLoan[]>('/api/loans'),
  deskReservations: () => request<DeskReservation[]>('/api/desk/reservations'),
  checkout: (reservationId: number, condition: ItemCondition, notes: string) =>
    request<DeskLoan>('/api/desk/checkouts', { method: 'POST', body: JSON.stringify({ reservationId, condition, notes }) }),
  deskLoans: () => request<DeskLoan[]>('/api/desk/loans'),
  returnLoan: (loanId: number, condition: ItemCondition, notes: string) =>
    request<DeskLoan>(`/api/desk/loans/${loanId}/return`, { method: 'POST', body: JSON.stringify({ condition, notes }) }),
  deskMenu: () => request<DeskMenu>('/api/desk/menu'),
}
