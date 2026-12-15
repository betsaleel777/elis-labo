import { registerPlugin } from '@capacitor/core'
import type { AnalyseRequestPlugin } from '~/types/analyse-request'
import type { AuthPlugin } from '~/types/auth'
import type { ClientPlugin } from '~/types/client'
import type { ContactPlugin } from '~/types/contact'
import type { SampleConditionPlugin } from '~/types/sample-condition'
import type { SamplePreservationPlugin } from '~/types/sample-preservation'
import type { SampleTypePlugin } from '~/types/sample-type'
import type { SamplingDeviationPlugin } from '~/types/sampling-deviation'
import type { StorageLocationPlugin } from '~/types/storage-location'

const AnalyseRequestNative = registerPlugin<AnalyseRequestPlugin>('AnalyseRequest')
const AuthNative = registerPlugin<AuthPlugin>('Auth')
const ClientNative = registerPlugin<ClientPlugin>('Client')
const ContactNative = registerPlugin<ContactPlugin>('Contact')
const SampleConditionNative = registerPlugin<SampleConditionPlugin>('SampleCondition')
const SamplePreservationNative = registerPlugin<SamplePreservationPlugin>('SamplePreservation')
const SampleTypeNative = registerPlugin<SampleTypePlugin>('SampleType')
const SamplingDeviationNative = registerPlugin<SamplingDeviationPlugin>('SamplingDeviation')
const StorageLocationNative = registerPlugin<StorageLocationPlugin>('StorageLocation')

export {
  AnalyseRequestNative,
  AuthNative,
  ClientNative,
  ContactNative,
  SampleConditionNative,
  SamplePreservationNative,
  SampleTypeNative,
  SamplingDeviationNative,
  StorageLocationNative,
}
