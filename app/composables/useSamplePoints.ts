import { SamplePointNative } from '~/native'
import type { SamplePoint } from '~/types/sample-point'
import { apiErrorKey } from '~/utils/api'

export function useSamplePoints() {
  const getList = useAsyncData<SamplePoint[]>(
    'sample-points-local',
    async () => (await SamplePointNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchSamplePoints = useAsyncData<SamplePoint[]>(
    'sample-points-server',
    async () => (await SamplePointNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchSamplePoints.execute()
    return fetchSamplePoints.error.value
      ? apiErrorKey(fetchSamplePoints.error.value)
      : null
  }

  return {
    getList,
    fetchSamplePoints,
    fetchInitialData,
  }
}
