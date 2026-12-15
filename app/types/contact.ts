import type { SelectListPlugin } from '~/types/api'

interface Contact {
  id: number
  uid: string
  title: string
  email: string | null
}

type ContactPlugin = SelectListPlugin<Contact>

export type { Contact, ContactPlugin }
