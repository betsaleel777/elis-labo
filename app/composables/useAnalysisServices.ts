import { AnalysisServiceNative } from '~/native'
import type { AnalysisService } from '~/types/analysis-service'
import { apiErrorKey } from '~/utils/api'

export function useAnalysisServices() {
  const getList = useAsyncData<AnalysisService[]>(
    'analysis-services-local',
    async () => (await AnalysisServiceNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchAnalysisServices = useAsyncData<AnalysisService[]>(
    'analysis-services-server',
    async () => (await AnalysisServiceNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchAnalysisServices.execute()
    return fetchAnalysisServices.error.value
      ? apiErrorKey(fetchAnalysisServices.error.value)
      : null
  }

  return {
    getList,
    fetchAnalysisServices,
    fetchInitialData,
  }
}
