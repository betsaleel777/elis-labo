import * as v from 'valibot'
import type { AnalyseRequest } from '~/types/analyse-request'

type Translate = (key: string) => string

const nullableText = v.pipe(
  v.optional(v.string(), ''),
  v.transform(value => value.trim() || null),
)

const uidList = v.optional(v.array(v.string()), () => [])

const createNullableDate = (t: Translate) => v.optional(
  v.union([
    v.pipe(v.literal(''), v.transform(() => null)),
    v.pipe(v.string(), v.isoDate(t('validation.dateInvalid'))),
  ]),
  '',
)

const createStepOneSchema = (t: Translate) => v.object({
  clientUid: v.pipe(v.string(), v.nonEmpty(t('validation.clientRequired'))),
  clientLabel: nullableText,
  contactUid: v.pipe(v.string(), v.nonEmpty(t('validation.contactRequired'))),
  contactLabel: nullableText,
  ccContactUids: uidList,
  ccEmails: v.pipe(
    nullableText,
    v.check(
      value => value === null || value.split(',').every(email => v.is(v.pipe(v.string(), v.email()), email.trim())),
      t('validation.emailsInvalid'),
    ),
  ),
  numberOfSamples: v.optional(
    v.pipe(
      v.number(t('validation.samplesNumber')),
      v.integer(t('validation.samplesInteger')),
      v.minValue(1, t('validation.samplesMin')),
    ),
    1,
  ),
  clientSampleId: nullableText,
  primarySampleUid: nullableText,
  composed: v.optional(v.boolean(), false),
})

const createStepTwoSchema = (t: Translate) => v.object({
  dateSampled: v.pipe(
    v.string(),
    v.nonEmpty(t('validation.dateSampledRequired')),
    v.isoDate(t('validation.dateInvalid')),
  ),
  // SENAITE exige SampleType à la création : c'est lui qui détermine les
  // analyses applicables, les contenants et les délais de conservation.
  sampleTypeUid: v.pipe(v.string(), v.nonEmpty(t('validation.sampleTypeRequired'))),
  sampleTypeLabel: nullableText,
  samplePointUid: nullableText,
  samplePointLabel: nullableText,
  samplingDeviationUid: nullableText,
  environmentalConditions: nullableText,
  sampleConditionUid: nullableText,
  containerUid: nullableText,
  preservationUid: nullableText,
  preservationDate: createNullableDate(t),
  storedByUid: nullableText,
  storageLocationUid: nullableText,
})

// Au moins une analyse, un modèle ou un profil. L'erreur s'affiche sur le champ des analyses.
const hasAnalysis = (input: { analysisServiceUids: string[], sampleTemplateUid: string | null, analysisProfileUids: string[] }) =>
  !!(input.analysisServiceUids.length || input.sampleTemplateUid || input.analysisProfileUids.length)
const analysisPaths = [['analysisServiceUids'], ['sampleTemplateUid'], ['analysisProfileUids']] as const

const stepThreeFields = v.object({
  analysisServiceUids: uidList,
  sampleTemplateUid: nullableText,
  analysisProfileUids: uidList,
  analysisSpecificationUid: nullableText,
  publicationSpecificationUid: nullableText,
})

const createStepThreeSchema = (t: Translate) => v.pipe(
  stepThreeFields,
  v.forward(v.partialCheck(analysisPaths, hasAnalysis, t('validation.analysisRequired')), ['analysisServiceUids']),
)

const stepFourSchema = v.object({
  clientOrderNumber: nullableText,
  clientReference: nullableText,
  // Bika : 1 = priorité maximale, 5 = minimale, 3 par défaut.
  priority: v.optional(
    v.pipe(v.number(), v.integer(), v.minValue(1), v.maxValue(5)),
    3,
  ),
  excludeFromInvoice: v.optional(v.boolean(), false),
  batchSubGroupUid: nullableText,
  remarks: nullableText,
  internalUse: v.optional(v.boolean(), false),
})

const createAnalyseRequestSchema = (t: Translate) => v.pipe(
  v.object({
    ...createStepOneSchema(t).entries,
    ...createStepTwoSchema(t).entries,
    ...stepThreeFields.entries,
    ...stepFourSchema.entries,
  }),
  v.forward(v.partialCheck(analysisPaths, hasAnalysis, t('validation.analysisRequired')), ['analysisServiceUids']),
)

export type StepOneState = v.InferInput<ReturnType<typeof createStepOneSchema>>
export type StepTwoState = v.InferInput<ReturnType<typeof createStepTwoSchema>>
export type StepThreeState = v.InferInput<ReturnType<typeof createStepThreeSchema>>
export type StepFourState = v.InferInput<typeof stepFourSchema>
export type AnalyseRequestFormState = v.InferInput<ReturnType<typeof createAnalyseRequestSchema>>

const createInitialState = (): AnalyseRequestFormState => ({
  clientUid: '',
  clientLabel: undefined,
  contactUid: '',
  contactLabel: undefined,
  ccContactUids: [],
  ccEmails: undefined,
  numberOfSamples: 1,
  clientSampleId: undefined,
  primarySampleUid: undefined,
  composed: false,

  dateSampled: '',
  sampleTypeUid: '',
  sampleTypeLabel: undefined,
  samplePointUid: undefined,
  samplePointLabel: undefined,
  samplingDeviationUid: undefined,
  environmentalConditions: undefined,
  sampleConditionUid: undefined,
  containerUid: undefined,
  preservationUid: undefined,
  preservationDate: undefined,
  storedByUid: undefined,
  storageLocationUid: undefined,

  analysisServiceUids: [],
  sampleTemplateUid: undefined,
  analysisProfileUids: [],
  analysisSpecificationUid: undefined,
  publicationSpecificationUid: undefined,

  clientOrderNumber: undefined,
  clientReference: undefined,
  priority: 3,
  excludeFromInvoice: false,
  batchSubGroupUid: undefined,
  remarks: undefined,
  internalUse: false,
})

export const useAnalyseRequestForm = () => {
  const { t } = useI18n()
  const { create } = useAnalyseRequest()
  const state = useState<AnalyseRequestFormState>('analyse-request-form', createInitialState)
  const reset = () => state.value = createInitialState()
  const isStepValid = (schema: v.GenericSchema) => v.is(schema, state.value)

  const stepOneSchema = createStepOneSchema(t)
  const stepTwoSchema = createStepTwoSchema(t)
  const stepThreeSchema = createStepThreeSchema(t)
  const analyseRequestSchema = createAnalyseRequestSchema(t)

  /**
   * Seul chemin d'envoi vers Kotlin : `state` porte le type d'entrée du schéma, donc
   * des chaînes vides. `v.parse` applique les `transform` et rend les `null` attendus.
   */
  const submit = async (): Promise<AnalyseRequest> =>
    await create(v.parse(analyseRequestSchema, state.value))

  return {
    state,
    reset,
    isStepValid,
    submit,
    stepOneSchema,
    stepTwoSchema,
    stepThreeSchema,
    stepFourSchema,
    analyseRequestSchema,
  }
}
