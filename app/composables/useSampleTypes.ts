import { SampleTypeNative } from '~/native'
import type { SampleType } from '~/types/sample-type'
import { apiErrorKey } from '~/utils/api'

export function useSampleTypes() {
  const getList = useAsyncData<SampleType[]>(
    'sample-types-local',
    async () => (await SampleTypeNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchSampleTypes = useAsyncData<SampleType[]>(
    'sample-types-server',
    async () => (await SampleTypeNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchSampleTypes.execute()
    return fetchSampleTypes.error.value ? apiErrorKey(fetchSampleTypes.error.value) : null
  }

  return {
    getList,
    fetchSampleTypes,
    fetchInitialData,
  }
}
