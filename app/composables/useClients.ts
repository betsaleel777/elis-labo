import { ClientNative } from '~/native'
import type { Client } from '~/types/client'
import { clientErrorMessage } from '~/utils/client'

export function useClients() {
  const toast = useToast()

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
   * Téléchargement initial, juste après une connexion réussie.
   *
   * Ne rejette jamais : execute() dépose l'échec dans fetchClients.error au
   * lieu de le relancer. Les identifiants sont déjà enregistrés et l'application
   * reste utilisable, un échec n'est donc qu'un avertissement.
   */
  const fetchInitialData = async () => {
    await fetchClients.execute()
    if (fetchClients.error.value) {
      toast.add({
        title: 'Données non téléchargées',
        description: clientErrorMessage(fetchClients.error.value),
        color: 'warning',
      })
    }
  }

  return {
    getList,
    fetchClients,
    fetchInitialData,
  }
}
