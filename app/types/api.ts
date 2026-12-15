/**
 * Codes portés par `err.code` quand un appel natif est rejeté.
 *
 * Ce sont les branches d'ApiResult (voir ApiTransport.kt), traduites à
 * l'identique par chaque plugin : ils sont donc communs à tous les domaines.
 */
type ErrorCode =
  | 'OFFLINE'
  | 'UNAUTHORIZED'
  | 'INVALID_URL'
  | 'INVALID_RESPONSE'
  | 'SERVER_ERROR'

/** Forme commune des plugins de listes de référence (ClientPlugin.kt et ses jumeaux). */
interface SelectListPlugin<T> {
  fetchList(): Promise<{ items: T[] }>
  getSelectList(): Promise<{ items: T[] }>
}

export type { ErrorCode, SelectListPlugin }
