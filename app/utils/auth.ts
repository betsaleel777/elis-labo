import type { LoginErrorCode } from '~/types/auth'

/** Clé de traduction selon le code renvoyé par AuthPlugin.login (voir AuthPlugin.kt). */
const loginErrorKeys: Record<LoginErrorCode, string> = {
  INVALID_CREDENTIALS: 'errors.login.INVALID_CREDENTIALS',
  INVALID_URL: 'errors.login.INVALID_URL',
  OFFLINE: 'errors.login.OFFLINE',
  INVALID_RESPONSE: 'errors.login.INVALID_RESPONSE',
  SERVER_ERROR: 'errors.login.SERVER_ERROR',
}

const loginErrorKey = (error: unknown): string => {
  const code = (error as { code?: string } | null)?.code
  if (code && code in loginErrorKeys) {
    return loginErrorKeys[code as LoginErrorCode]
  }
  return 'errors.login.fallback'
}

export { loginErrorKeys, loginErrorKey }
