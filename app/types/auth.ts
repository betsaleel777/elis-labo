import type { Credentials } from "~/composables/useAuthForm"

interface UserProfile {
  username: string
  fullname?: string | null
  email?: string | null
  roles: string[]
  authenticated: boolean
}

interface AuthState {
  loggedIn: boolean
  profile?: UserProfile | null
  firstConnexion: boolean
}

/** Codes portés par `err.code` quand `login` est rejeté (voir AuthPlugin.kt). */
type LoginErrorCode =
  | 'INVALID_CREDENTIALS'
  | 'INVALID_URL'
  | 'OFFLINE'
  | 'INVALID_RESPONSE'
  | 'SERVER_ERROR'

interface AuthPlugin {
  login(credentials: Credentials): Promise<UserProfile>
  getState(): Promise<AuthState>
  logout(): Promise<void>
}

export type {Credentials, UserProfile, AuthState, LoginErrorCode, AuthPlugin}
