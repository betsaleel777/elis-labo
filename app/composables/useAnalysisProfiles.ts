import { AnalysisProfileNative } from '~/native'
import type { AnalysisProfile } from '~/types/analysis-profile'
import { apiErrorKey } from '~/utils/api'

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
   * @returns la clé du message à afficher, ou null si le téléchargement a réussi.
   */
  const fetchInitialData = async (): Promise<string | null> => {
    await fetchAnalysisProfiles.execute()
    return fetchAnalysisProfiles.error.value
      ? apiErrorKey(fetchAnalysisProfiles.error.value)
      : null
  }

  return {
    getList,
    fetchAnalysisProfiles,
    fetchInitialData,
  }
}
