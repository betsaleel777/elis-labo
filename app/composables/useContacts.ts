import { ContactNative } from '~/native'
import type { Contact } from '~/types/contact'
import { apiErrorKey } from '~/utils/api'

export function useContacts() {
  const getList = useAsyncData<Contact[]>(
    'contacts-local',
    async () => (await ContactNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchContacts = useAsyncData<Contact[]>(
    'contacts-server',
    async () => (await ContactNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchContacts.execute()
    return fetchContacts.error.value ? apiErrorKey(fetchContacts.error.value) : null
  }

  return {
    getList,
    fetchContacts,
    fetchInitialData,
  }
}
