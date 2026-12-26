type SyncStatus = 'PENDING' | 'SYNCED' | 'FAIL'

/**
 * Raison d'un envoi non abouti, portée par `syncError` (voir SyncErrorCode dans
 * models/AnalyseRequest.kt). Kotlin n'envoie que le code, le front le traduit.
 */
type SyncErrorCode =
  | 'OFFLINE'
  | 'UNAUTHORIZED'
  | 'SERVER_ERROR'
  | 'ALREADY_PROCESSED'
  | 'CLIENT_NOT_FOUND'
  | 'INVALID_URL'
  | 'INVALID_RESPONSE'

/** Codes portés par `err.code` quand AnalyseRequestPlugin rejette (voir AnalyseRequestService.kt). */
type AnalyseRequestErrorCode =
  | 'INVALID_INPUT'
  | 'CLIENT_NOT_FOUND'
  | 'CLIENT_PATH_MISSING'
  | 'SAVE_FAILED'
  | 'LIST_FAILED'

interface AnalyseRequest {
  id: number
  clientUid: string
  clientLabel: string | null
  contactUid: string
  contactLabel: string | null
  ccContactUids: string[]
  ccEmails: string | null
  numberOfSamples: number
  clientSampleId: string | null
  primarySampleUid: string | null
  composed: boolean
  dateSampled: string              // 'YYYY-MM-DD'
  sampleTypeUid: string
  sampleTypeLabel: string | null
  samplePointUid: string | null
  samplePointLabel: string | null
  samplingDeviationUid: string | null
  environmentalConditions: string | null
  sampleConditionUid: string | null
  containerUid: string | null
  preservationUid: string | null
  preservationDate: string | null  // 'YYYY-MM-DD'
  storedByUid: string | null
  storageLocationUid: string | null
  analysisServiceUids: string[]
  sampleTemplateUid: string | null
  analysisProfileUids: string[]
  analysisSpecificationUid: string | null
  publicationSpecificationUid: string | null
  clientOrderNumber: string | null
  clientReference: string | null
  priority: number
  excludeFromInvoice: boolean
  batchSubGroupUid: string | null
  remarks: string | null
  internalUse: boolean
  status: SyncStatus
  remoteUid: string | null
  /** Un code, pas une phrase : à passer dans `syncErrorKey` pour l'affichage. */
  syncError: SyncErrorCode | null
  createdAt: string                // ISO 8601
  updatedAt: string                // ISO 8601
}

interface AnalyseRequestPlugin {
  list(): Promise<{ items: AnalyseRequest[] }>
  create(input: AnalyseRequestInput): Promise<AnalyseRequest>
}

type RequiredInput = 'clientUid' | 'contactUid' | 'dateSampled' | 'sampleTypeUid'
type LocalOnly = 'id' | 'status' | 'remoteUid' | 'syncError' | 'createdAt' | 'updatedAt'

type AnalyseRequestInput = Pick<AnalyseRequest, RequiredInput> & Partial<Omit<AnalyseRequest, RequiredInput | LocalOnly>>

export type {
  AnalyseRequestInput,
  SyncStatus,
  SyncErrorCode,
  AnalyseRequestErrorCode,
  AnalyseRequest,
  AnalyseRequestPlugin,
}
