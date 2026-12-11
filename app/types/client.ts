interface Client {
  id: number
  uid: string
  title: string
  email: string | null
}

/** Codes portés par `err.code` quand un appel est rejeté (voir ClientPlugin.kt). */
type ClientErrorCode =
  | 'OFFLINE'
  | 'UNAUTHORIZED'
  | 'INVALID_URL'
  | 'INVALID_RESPONSE'
  | 'SERVER_ERROR'

interface ClientPlugin {
  fetchList(): Promise<{ items: Client[] }>
  getSelectList(): Promise<{ items: Client[] }>
}

export type { Client, ClientErrorCode, ClientPlugin }
