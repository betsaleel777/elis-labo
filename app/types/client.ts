import type { SelectListPlugin } from '~/types/api'

interface Client {
  id: number
  uid: string
  title: string
  /** Chemin Plone du client, « /JDJ/clients/client-1 ». */
  path: string
  email: string | null
}

type ClientPlugin = SelectListPlugin<Client>

export type { Client, ClientPlugin }
