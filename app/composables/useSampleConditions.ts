import { SampleConditionNative } from '~/native'
import type { SampleCondition } from '~/types/sample-condition'
import { apiErrorKey } from '~/utils/api'

export function useSampleConditions() {
  const getList = useAsyncData<SampleCondition[]>(
    'sample-conditions-local',
    async () => (await SampleConditionNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchSampleConditions = useAsyncData<SampleCondition[]>(
    'sample-conditions-server',
    async () => (await SampleConditionNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchSampleConditions.execute()
    return fetchSampleConditions.error.value
      ? apiErrorKey(fetchSampleConditions.error.value)
      : null
  }

  return {
    getList,
    fetchSampleConditions,
    fetchInitialData,
  }
}
