import { SampleContainerNative } from '~/native'
import type { SampleContainer } from '~/types/sample-container'
import { apiErrorKey } from '~/utils/api'

export function useSampleContainers() {
  const getList = useAsyncData<SampleContainer[]>(
    'sample-containers-local',
    async () => (await SampleContainerNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchSampleContainers = useAsyncData<SampleContainer[]>(
    'sample-containers-server',
    async () => (await SampleContainerNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchSampleContainers.execute()
    return fetchSampleContainers.error.value
      ? apiErrorKey(fetchSampleContainers.error.value)
      : null
  }

  return {
    getList,
    fetchSampleContainers,
    fetchInitialData,
  }
}
