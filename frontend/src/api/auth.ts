export interface AuthRequest {        // mirrors AuthRequest.java
    email: string
    password: string
}

export interface TokenResponse {      // mirrors TokenResponse.java (used in Part 2)
    id: number
    role: string
    token: string
}

export async function register(request: AuthRequest): Promise<void> {
    const response = await fetch('/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(request),
    })

    if (response.status === 201) return
    if (response.status === 409) throw new Error('This email is already registered')
    if (response.status === 400) throw new Error('Enter a valid email and a password of 8–20 characters')
    if (response.status === 502 || response.status === 503) throw new Error('Server is not reachable. Please try again later.')
    throw new Error(`Registration failed (${response.status})`)
}

export async function login(request: AuthRequest): Promise<TokenResponse> {
  const response = await fetch('/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(request),
  })

  if (response.ok) return (await response.json()) as TokenResponse
  if (response.status === 401) throw new Error('Invalid email or password')
  if (response.status === 400) throw new Error('Enter a valid email and a password of 8–20 characters')
  if (response.status === 502 || response.status === 503) throw new Error('Server is not reachable. Please try again later.')
  throw new Error(`Login failed (${response.status})`)
}