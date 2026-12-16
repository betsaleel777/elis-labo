import { AnalysisProfileNative } from '~/native'
import type { AnalysisProfile } from '~/types/analysis-profile'
import { errorMessage } from '~/utils/api'

export function useAnalysisProfiles() {
  const getList = useAsyncData<AnalysisProfile[]>(
    'analysis-profiles-local',
    async () => (await AnalysisProfileNative.getSelectList()).items,
    { default: () => [], immediate: false },
  )
  const fetchAnalysisProfiles = useAsyncData<AnalysisProfile[]>(
    'analysis-profiles-server',
    async () => (await AnalysisProfileNative.fetchList()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Téléchargement initial, à lancer juste après une connexion réussie.
   * @returns le message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchAnalysisProfiles.execute()
    return fetchAnalysisProfiles.error.value
      ? errorMessage(fetchAnalysisProfiles.error.value)
      : null
  }

  return {
    getList,
    fetchAnalysisProfiles,
    fetchInitialData,
  }
}
