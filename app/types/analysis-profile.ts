import type { SelectListPlugin } from '~/types/api'

interface AnalysisProfile {
  id: number
  uid: string
  title: string
  description: string | null
}

type AnalysisProfilePlugin = SelectListPlugin<AnalysisProfile>

export type { AnalysisProfile, AnalysisProfilePlugin }
