import { useState } from 'react'
import { useAuth } from '../auth/AuthContext'
import LoginForm from './LoginForm'
import RegisterForm from './RegisterPage'

type Tab = 'login' | 'register'

export default function AuthPanel() {
  const { user, logout } = useAuth()
  const [tab, setTab] = useState<Tab>('login')
  const [registeredEmail, setRegisteredEmail] = useState<string | null>(null)

  if (user) {
    return (
      <div className="card">
        <p>Signed in as <strong>{user.email}</strong></p>
        <p className="muted">Role: {user.role}</p>
        <button onClick={logout}>Log out</button>
      </div>
    )
  }

  function handleRegistered(email: string) {
    setRegisteredEmail(email)
    setTab('login')
  }

  return (
    <div className="card">
      <div className="tabs">
        <button type="button" className={tab === 'login' ? 'tab active' : 'tab'}
                onClick={() => setTab('login')}>Log in</button>
        <button type="button" className={tab === 'register' ? 'tab active' : 'tab'}
                onClick={() => setTab('register')}>Register</button>
      </div>

      {registeredEmail && tab === 'login' && (
        <p className="notice">Account created for {registeredEmail}. Log in below.</p>
      )}

      {tab === 'login'
        ? <LoginForm key={registeredEmail ?? 'login'} initialEmail={registeredEmail ?? ''} />
        : <RegisterForm onRegistered={handleRegistered} />}
    </div>
  )
}