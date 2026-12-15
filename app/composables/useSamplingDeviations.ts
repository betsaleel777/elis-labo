import { SamplingDeviationNative } from '~/native'
import type { SamplingDeviation } from '~/types/sampling-deviation'
import { errorMessage } from '~/utils/api'

export function useSamplingDeviations() {
  const getList = useAsyncData<SamplingDeviation[]>(
    'sampling-deviations-local',
    async () => (await SamplingDeviationNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchSamplingDeviations = useAsyncData<SamplingDeviation[]>(
    'sampling-deviations-server',
    async () => (await SamplingDeviationNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns le message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchSamplingDeviations.execute()
    return fetchSamplingDeviations.error.value
      ? errorMessage(fetchSamplingDeviations.error.value)
      : null
  }

  return {
    getList,
    fetchSamplingDeviations,
    fetchInitialData,
  }
}
