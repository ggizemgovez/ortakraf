import { createContext, useContext, useState, type ReactNode } from 'react'
import { Navigate } from 'react-router'
import { api, loadSession, saveSession, type Role, type Session } from './api'

interface AuthState {
  session: Session | null
  login: (email: string, password: string) => Promise<Session>
  logout: () => void
}

const AuthContext = createContext<AuthState | null>(null)

/** Keeps the login token in the browser (localStorage), so a page reload stays logged in (T-09.4). */
export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(loadSession)

  const login = async (email: string, password: string) => {
    const s = await api.login(email, password)
    saveSession(s)
    setSession(s)
    return s
  }

  const logout = () => {
    saveSession(null)
    setSession(null)
  }

  return <AuthContext.Provider value={{ session, login, logout }}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider')
  return ctx
}

/** A protected route: without a login the user goes to the login page. */
export function RequireLogin({ role, children }: { role?: Role; children: ReactNode }) {
  const { session } = useAuth()
  if (!session) return <Navigate to="/login" replace />
  if (role && session.role !== role) return <Navigate to="/" replace />
  return <>{children}</>
}

/** Where a user lands after login: members go to the catalogue, employees to the desk. */
export function homePath(role: Role) {
  return role === 'EMPLOYEE' ? '/desk' : '/catalogue'
}
