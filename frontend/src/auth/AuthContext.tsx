import { createContext, useContext, useState, type ReactNode } from 'react'
import { login as loginRequest, type AuthRequest } from '../api/auth'

export interface AuthUser {
  id: number
  email: string
  role: string
  token: string
}

interface AuthContextValue {
  user: AuthUser | null
  login: (request: AuthRequest) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)
const STORAGE_KEY = 'auth'

function loadUser(): AuthUser | null {
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    return saved ? (JSON.parse(saved) as AuthUser) : null
  } catch {
    return null
  }
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<AuthUser | null>(loadUser)   // read once, on first render

  async function login(request: AuthRequest) {
    const response = await loginRequest(request)
    const loggedIn: AuthUser = { ...response, email: request.email }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(loggedIn))
    setUser(loggedIn)
  }

  function logout() {
    localStorage.removeItem(STORAGE_KEY)
    setUser(null)
  }

  return (
    <AuthContext.Provider value={{ user, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside <AuthProvider>')
  return context
}