import { AnalysisSpecificationNative } from '~/native'
import type { AnalysisSpecification } from '~/types/analysis-specification'
import { apiErrorKey } from '~/utils/api'

export function useAnalysisSpecifications() {
  const getList = useAsyncData<AnalysisSpecification[]>(
    'analysis-specifications-local',
    async () => (await AnalysisSpecificationNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchAnalysisSpecifications = useAsyncData<AnalysisSpecification[]>(
    'analysis-specifications-server',
    async () => (await AnalysisSpecificationNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchAnalysisSpecifications.execute()
    return fetchAnalysisSpecifications.error.value
      ? apiErrorKey(fetchAnalysisSpecifications.error.value)
      : null
  }

  return {
    getList,
    fetchAnalysisSpecifications,
    fetchInitialData,
  }
}
