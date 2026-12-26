import type { SelectListPlugin } from '~/types/api'

interface SamplePoint {
  id: number
  uid: string
  title: string
  description: string | null
}

type SamplePointPlugin = SelectListPlugin<SamplePoint>

export type { SamplePoint, SamplePointPlugin }
