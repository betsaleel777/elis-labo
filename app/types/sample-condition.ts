import type { SelectListPlugin } from '~/types/api'

interface SampleCondition {
  id: number
  uid: string
  title: string
  description: string | null
}

type SampleConditionPlugin = SelectListPlugin<SampleCondition>

export type { SampleCondition, SampleConditionPlugin }
