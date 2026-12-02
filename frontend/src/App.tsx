import { Link, Navigate, Route, Routes } from 'react-router'
import AuthPanel from './components/AuthPanel'
import HomePage from './pages/HomePage'

export default function App() {
  return (
    <>
      <header>
        <Link to="/" className="brand">Ticket Booking</Link>
      </header>

      <div className="layout">
        <main>
          <Routes>
            <Route path="/" element={<HomePage />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </main>

        <aside>
          <AuthPanel />
        </aside>
      </div>
    </>
  )
}