import type { SelectListPlugin } from '~/types/api'

interface LabContact {
  id: number
  uid: string
  title: string
  email: string | null
}

type LabContactPlugin = SelectListPlugin<LabContact>

export type { LabContact, LabContactPlugin }
