import type { SelectListPlugin } from '~/types/api'

interface AnalysisService {
  id: number
  uid: string
  title: string
  description: string | null
}

type AnalysisServicePlugin = SelectListPlugin<AnalysisService>

export type { AnalysisService, AnalysisServicePlugin }
