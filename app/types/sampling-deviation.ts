import type { SelectListPlugin } from '~/types/api'

interface SamplingDeviation {
  id: number
  uid: string
  title: string
  description: string | null
}

type SamplingDeviationPlugin = SelectListPlugin<SamplingDeviation>

export type { SamplingDeviation, SamplingDeviationPlugin }
