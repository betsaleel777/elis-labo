import { registerPlugin } from '@capacitor/core'
import type { AnalyseRequestPlugin } from '~/types/analyse-request'
import type { AnalysisProfilePlugin } from '~/types/analysis-profile'
import type { AnalysisServicePlugin } from '~/types/analysis-service'
import type { AnalysisSpecificationPlugin } from '~/types/analysis-specification'
import type { AuthPlugin } from '~/types/auth'
import type { ClientPlugin } from '~/types/client'
import type { ContactPlugin } from '~/types/contact'
import type { LabContactPlugin } from '~/types/lab-contact'
import type { SampleConditionPlugin } from '~/types/sample-condition'
import type { SampleContainerPlugin } from '~/types/sample-container'
import type { SamplePointPlugin } from '~/types/sample-point'
import type { SamplePreservationPlugin } from '~/types/sample-preservation'
import type { SampleTypePlugin } from '~/types/sample-type'
import type { SamplingDeviationPlugin } from '~/types/sampling-deviation'
import type { StorageLocationPlugin } from '~/types/storage-location'

const AnalyseRequestNative = registerPlugin<AnalyseRequestPlugin>('AnalyseRequest')
const AnalysisProfileNative = registerPlugin<AnalysisProfilePlugin>('AnalysisProfile')
const AnalysisServiceNative = registerPlugin<AnalysisServicePlugin>('AnalysisService')
const AnalysisSpecificationNative = registerPlugin<AnalysisSpecificationPlugin>('AnalysisSpecification')
const AuthNative = registerPlugin<AuthPlugin>('Auth')
const ClientNative = registerPlugin<ClientPlugin>('Client')
const ContactNative = registerPlugin<ContactPlugin>('Contact')
const LabContactNative = registerPlugin<LabContactPlugin>('LabContact')
const SampleConditionNative = registerPlugin<SampleConditionPlugin>('SampleCondition')
const SampleContainerNative = registerPlugin<SampleContainerPlugin>('SampleContainer')
const SamplePointNative = registerPlugin<SamplePointPlugin>('SamplePoint')
const SamplePreservationNative = registerPlugin<SamplePreservationPlugin>('SamplePreservation')
const SampleTypeNative = registerPlugin<SampleTypePlugin>('SampleType')
const SamplingDeviationNative = registerPlugin<SamplingDeviationPlugin>('SamplingDeviation')
const StorageLocationNative = registerPlugin<StorageLocationPlugin>('StorageLocation')

export {
  AnalyseRequestNative,
  AnalysisProfileNative,
  AnalysisServiceNative,
  AnalysisSpecificationNative,
  AuthNative,
  ClientNative,
  ContactNative,
  LabContactNative,
  SampleConditionNative,
  SampleContainerNative,
  SamplePointNative,
  SamplePreservationNative,
  SampleTypeNative,
  SamplingDeviationNative,
  StorageLocationNative,
}
