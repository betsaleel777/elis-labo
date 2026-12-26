import { ClientNative } from '~/native'
import type { Client } from '~/types/client'
import { apiErrorKey } from '~/utils/api'

export function useClients() {
  const getList = useAsyncData<Client[]>(
    'clients-local',
    async () => (await ClientNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchClients = useAsyncData<Client[]>(
    'clients-server',
    async () => (await ClientNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchClients.execute()
    return fetchClients.error.value ? apiErrorKey(fetchClients.error.value) : null
  }

  return {
    getList,
    fetchClients,
    fetchInitialData,
  }
}
