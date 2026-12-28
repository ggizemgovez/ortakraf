import { BrowserRouter, Link, Navigate, Route, Routes, useNavigate } from 'react-router'
import { AuthProvider, homePath, RequireLogin, useAuth } from './auth'
import { CataloguePage } from './pages/CataloguePage'
import { CheckoutPage } from './pages/CheckoutPage'
import { DeskPage } from './pages/DeskPage'
import { ItemDetailsPage } from './pages/ItemDetailsPage'
import { LoansPage } from './pages/LoansPage'
import { LoginPage } from './pages/LoginPage'
import { RegisterPage } from './pages/RegisterPage'
import { ReservationsPage } from './pages/ReservationsPage'
import { ReturnPage } from './pages/ReturnPage'

function Header() {
  const { session, logout } = useAuth()
  const navigate = useNavigate()
  return (
    <header className="topbar">
      <Link to={session ? homePath(session.role) : '/login'} className="brand">
        <span className="logo" aria-hidden>▦</span> OrtakRaf
      </Link>
      {session && (
        <nav className="userbar">
          {session.role === 'MEMBER' && (
            <>
              <Link to="/catalogue">Catalogue</Link>
              <Link to="/reservations">My reservations</Link>
              <Link to="/loans">My loans</Link>
            </>
          )}
          {session.role === 'EMPLOYEE' && <Link to="/desk">Desk</Link>}
          <span className="muted">{session.fullName} · {session.role === 'EMPLOYEE' ? 'Employee' : 'Member'}</span>
          <button className="link" onClick={() => { logout(); navigate('/login') }}>Log out</button>
        </nav>
      )}
    </header>
  )
}

function Home() {
  const { session } = useAuth()
  return <Navigate to={session ? homePath(session.role) : '/login'} replace />
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Header />
        <main className="container">
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route path="/catalogue" element={<RequireLogin><CataloguePage /></RequireLogin>} />
            <Route path="/items/:id" element={<RequireLogin><ItemDetailsPage /></RequireLogin>} />
            <Route path="/reservations" element={<RequireLogin role="MEMBER"><ReservationsPage /></RequireLogin>} />
            <Route path="/loans" element={<RequireLogin role="MEMBER"><LoansPage /></RequireLogin>} />
            <Route path="/desk" element={<RequireLogin role="EMPLOYEE"><DeskPage /></RequireLogin>} />
            <Route path="/desk/checkout" element={<RequireLogin role="EMPLOYEE"><CheckoutPage /></RequireLogin>} />
            <Route path="/desk/return" element={<RequireLogin role="EMPLOYEE"><ReturnPage /></RequireLogin>} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>
      </BrowserRouter>
    </AuthProvider>
  )
}
