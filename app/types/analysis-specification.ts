import type { SelectListPlugin } from '~/types/api'

interface AnalysisSpecification {
  id: number
  uid: string
  title: string
  description: string | null
}

type AnalysisSpecificationPlugin = SelectListPlugin<AnalysisSpecification>

export type { AnalysisSpecification, AnalysisSpecificationPlugin }
