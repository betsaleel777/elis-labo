import { useClients } from '~/composables/useClients'
import { useContacts } from '~/composables/useContacts'
import { useSampleConditions } from '~/composables/useSampleConditions'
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
  const samplePreservations = useSamplePreservations()
  const storageLocations = useStorageLocations()
  const sampleConditions = useSampleConditions()
  const samplingDeviations = useSamplingDeviations()

  /**
   * @returns les messages à afficher, un par domaine en échec, sans doublon.
   * Tableau vide si tout a été téléchargé.
   */
  const fetchAll = async (): Promise<string[]> => {
    const messages = await Promise.all([
      clients.fetchInitialData(),
      contacts.fetchInitialData(),
      sampleTypes.fetchInitialData(),
      samplePreservations.fetchInitialData(),
      storageLocations.fetchInitialData(),
      sampleConditions.fetchInitialData(),
      samplingDeviations.fetchInitialData(),
    ])

    // le message d'erreur en evitant les repetitions
    return [...new Set(messages.filter((message): message is string => message !== null))]
  }

  return { fetchAll }
}
