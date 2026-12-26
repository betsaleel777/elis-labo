import type { AnalyseRequestErrorCode, SyncErrorCode } from '~/types/analyse-request'

/** Clé de traduction selon le code porté par `syncError` (voir SyncErrorCode dans models/AnalyseRequest.kt). */
const syncErrorKeys: Record<SyncErrorCode, string> = {
  OFFLINE: 'errors.sync.OFFLINE',
  UNAUTHORIZED: 'errors.sync.UNAUTHORIZED',
  SERVER_ERROR: 'errors.sync.SERVER_ERROR',
  ALREADY_PROCESSED: 'errors.sync.ALREADY_PROCESSED',
  CLIENT_NOT_FOUND: 'errors.sync.CLIENT_NOT_FOUND',
  INVALID_URL: 'errors.sync.INVALID_URL',
  INVALID_RESPONSE: 'errors.sync.INVALID_RESPONSE',
}

/** Clé de traduction selon le code renvoyé par AnalyseRequestPlugin (voir AnalyseRequestService.kt). */
const analyseRequestErrorKeys: Record<AnalyseRequestErrorCode, string> = {
  INVALID_INPUT: 'errors.analyseRequest.INVALID_INPUT',
  CLIENT_NOT_FOUND: 'errors.analyseRequest.CLIENT_NOT_FOUND',
  CLIENT_PATH_MISSING: 'errors.analyseRequest.CLIENT_PATH_MISSING',
  SAVE_FAILED: 'errors.analyseRequest.SAVE_FAILED',
  LIST_FAILED: 'errors.analyseRequest.LIST_FAILED',
}

/** Un code inconnu (ligne écrite par une version antérieure) retombe sur le message générique. */
const syncErrorKey = (code: SyncErrorCode | null): string =>
  code && code in syncErrorKeys ? syncErrorKeys[code] : 'errors.sync.fallback'

/**
 * Même double essai que `apiErrorKey` dans utils/api.ts : useAsyncData reconstruit
 * un H3Error et perd `code`, qui survit dans `cause`.
 */
const analyseRequestErrorKey = (error: unknown): string => {
  const source = error as { code?: string, cause?: { code?: string } } | null
  const code = source?.code ?? source?.cause?.code
  if (code && code in analyseRequestErrorKeys) {
    return analyseRequestErrorKeys[code as AnalyseRequestErrorCode]
  }
  return 'errors.analyseRequest.fallback'
}

export {
  syncErrorKeys,
  syncErrorKey,
  analyseRequestErrorKeys,
  analyseRequestErrorKey,
}
