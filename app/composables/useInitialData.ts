import { useAnalysisProfiles } from '~/composables/useAnalysisProfiles'
import { useAnalysisServices } from '~/composables/useAnalysisServices'
import { useAnalysisSpecifications } from '~/composables/useAnalysisSpecifications'
import { useClients } from '~/composables/useClients'
import { useContacts } from '~/composables/useContacts'
import { useLabContacts } from '~/composables/useLabContacts'
import { useSampleConditions } from '~/composables/useSampleConditions'
import { useSampleContainers } from '~/composables/useSampleContainers'
import { useSamplePoints } from '~/composables/useSamplePoints'
import { useSamplePreservations } from '~/composables/useSamplePreservations'
import { useSampleTypes } from '~/composables/useSampleTypes'
import { useSamplingDeviations } from '~/composables/useSamplingDeviations'
import { useStorageLocations } from '~/composables/useStorageLocations'

/**
 * Téléchargement initial de toutes les listes de référence
 */
export function useInitialData() {
  const clients = useClients()
  const contacts = useContacts()
  const sampleTypes = useSampleTypes()
  const samplePoints = useSamplePoints()
  const samplePreservations = useSamplePreservations()
  const storageLocations = useStorageLocations()
  const sampleConditions = useSampleConditions()
  const sampleContainers = useSampleContainers()
  const samplingDeviations = useSamplingDeviations()
  const analysisServices = useAnalysisServices()
  const analysisSpecifications = useAnalysisSpecifications()
  const labContacts = useLabContacts()
  const analysisProfiles = useAnalysisProfiles()

  /**
   * @returns les clés des messages à afficher, une par domaine en échec, sans doublon.
   * Tableau vide si tout a été téléchargé.
   */
  const fetchAll = async (): Promise<string[]> => {
    const messages = await Promise.all([
      clients.fetchInitialData(),
      contacts.fetchInitialData(),
      sampleTypes.fetchInitialData(),
      samplePoints.fetchInitialData(),
      samplePreservations.fetchInitialData(),
      storageLocations.fetchInitialData(),
      sampleConditions.fetchInitialData(),
      sampleContainers.fetchInitialData(),
      samplingDeviations.fetchInitialData(),
      analysisServices.fetchInitialData(),
      analysisSpecifications.fetchInitialData(),
      labContacts.fetchInitialData(),
      analysisProfiles.fetchInitialData(),
    ])

    // les clés en evitant les repetitions
    return [...new Set(messages.filter((message): message is string => message !== null))]
  }

  return { fetchAll }
}
