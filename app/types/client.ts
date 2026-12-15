import type { SelectListPlugin } from '~/types/api'

interface Client {
  id: number
  uid: string
  title: string
  email: string | null
}

type ClientPlugin = SelectListPlugin<Client>

export type { Client, ClientPlugin }
