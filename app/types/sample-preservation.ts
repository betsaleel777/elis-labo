import type { SelectListPlugin } from '~/types/api'

interface SamplePreservation {
  id: number
  uid: string
  title: string
  description: string | null
}

type SamplePreservationPlugin = SelectListPlugin<SamplePreservation>

export type { SamplePreservation, SamplePreservationPlugin }
