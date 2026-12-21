import type { SelectListPlugin } from '~/types/api'

interface SampleContainer {
  id: number
  uid: string
  title: string
  description: string | null
}

type SampleContainerPlugin = SelectListPlugin<SampleContainer>

export type { SampleContainer, SampleContainerPlugin }
