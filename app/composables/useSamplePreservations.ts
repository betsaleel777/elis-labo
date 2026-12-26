import { SamplePreservationNative } from '~/native'
import type { SamplePreservation } from '~/types/sample-preservation'
import { apiErrorKey } from '~/utils/api'

export function useSamplePreservations() {
  const getList = useAsyncData<SamplePreservation[]>(
    'sample-preservations-local',
    async () => (await SamplePreservationNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchSamplePreservations = useAsyncData<SamplePreservation[]>(
    'sample-preservations-server',
    async () => (await SamplePreservationNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchSamplePreservations.execute()
    return fetchSamplePreservations.error.value
      ? apiErrorKey(fetchSamplePreservations.error.value)
      : null
  }

  return {
    getList,
    fetchSamplePreservations,
    fetchInitialData,
  }
}
