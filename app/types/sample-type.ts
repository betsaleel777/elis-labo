import type { SelectListPlugin } from '~/types/api'

interface SampleType {
  id: number
  uid: string
  title: string
  description: string | null
}

type SampleTypePlugin = SelectListPlugin<SampleType>

export type { SampleType, SampleTypePlugin }
