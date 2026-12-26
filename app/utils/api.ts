import type { ErrorCode } from '~/types/api'

/** Clé de traduction selon le code renvoyé par un plugin de liste (voir ClientPlugin.kt). */
const apiErrorKeys: Record<ErrorCode, string> = {
  OFFLINE: 'errors.api.OFFLINE',
  UNAUTHORIZED: 'errors.api.UNAUTHORIZED',
  INVALID_URL: 'errors.api.INVALID_URL',
  INVALID_RESPONSE: 'errors.api.INVALID_RESPONSE',
  SERVER_ERROR: 'errors.api.SERVER_ERROR',
}

/**
 * useAsyncData passe l'erreur dans le createError de h3, qui reconstruit un
 * H3Error et ne recopie que message, stack, data et statusCode : `code` est
 * perdu. L'erreur d'origine survit en revanche dans `cause`, d'où le double essai.
 */
const apiErrorKey = (error: unknown): string => {
  const source = error as { code?: string, cause?: { code?: string } } | null
  const code = source?.code ?? source?.cause?.code
  if (code && code in apiErrorKeys) {
    return apiErrorKeys[code as ErrorCode]
  }
  return 'errors.api.fallback'
}

export { apiErrorKeys, apiErrorKey }
