import type { SelectListPlugin } from '~/types/api'

interface StorageLocation {
  id: number
  uid: string
  title: string
  description: string | null
}

type StorageLocationPlugin = SelectListPlugin<StorageLocation>

export type { StorageLocation, StorageLocationPlugin }
