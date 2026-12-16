import { LabContactNative } from '~/native'
import type { LabContact } from '~/types/lab-contact'
import { errorMessage } from '~/utils/api'

export function useLabContacts() {
  const getList = useAsyncData<LabContact[]>(
    'lab-contacts-local',
    async () => (await LabContactNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchLabContacts = useAsyncData<LabContact[]>(
    'lab-contacts-server',
    async () => (await LabContactNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns le message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchLabContacts.execute()
    return fetchLabContacts.error.value
      ? errorMessage(fetchLabContacts.error.value)
      : null
  }

  return {
    getList,
    fetchLabContacts,
    fetchInitialData,
  }
}
