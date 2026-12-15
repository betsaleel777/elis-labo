type SyncStatus = 'PENDING' | 'SYNCED' | 'FAIL'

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
  syncError: string | null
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

export type {AnalyseRequestInput, SyncStatus, AnalyseRequest, AnalyseRequestPlugin}
