import { StorageLocationNative } from '~/native'
import type { StorageLocation } from '~/types/storage-location'
import { apiErrorKey } from '~/utils/api'

export function useStorageLocations() {
  const getList = useAsyncData<StorageLocation[]>(
    'storage-locations-local',
    async () => (await StorageLocationNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchStorageLocations = useAsyncData<StorageLocation[]>(
    'storage-locations-server',
    async () => (await StorageLocationNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchStorageLocations.execute()
    return fetchStorageLocations.error.value
      ? apiErrorKey(fetchStorageLocations.error.value)
      : null
  }

  return {
    getList,
    fetchStorageLocations,
    fetchInitialData,
  }
}
