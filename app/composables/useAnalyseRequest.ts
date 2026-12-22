import { AnalyseRequestNative } from '~/native'
import type { AnalyseRequest, AnalyseRequestInput } from '~/types/analyse-request'

export function useAnalyseRequest() {
  const getList = useAsyncData<AnalyseRequest[]>(
    'analyse-requests-local',
    async () => (await AnalyseRequestNative.list()).items,
    { default: () => [], immediate: false },
  )

  /**
   * Enregistre en local puis tente l'envoi au serveur côté Kotlin.
   * L'entrée doit déjà être validée (voir `useAnalyseRequestForm`).
   */
  const create = async (input: AnalyseRequestInput): Promise<AnalyseRequest> => {
    const request = await AnalyseRequestNative.create(input)
    await getList.refresh()
    return request
  }

  return {
    getList,
    create,
  }
}
