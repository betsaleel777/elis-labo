<script setup lang="ts">
import { useAnalyseRequestForm } from '~/composables/useAnalyseRequestForm';
import { useLabContacts } from '~/composables/useLabContacts';
import { useSampleConditions } from '~/composables/useSampleConditions';
import { useSampleContainers } from '~/composables/useSampleContainers';
import { useSamplePoints } from '~/composables/useSamplePoints';
import { useSamplePreservations } from '~/composables/useSamplePreservations';
import { useSampleTypes } from '~/composables/useSampleTypes';
import { useSamplingDeviations } from '~/composables/useSamplingDeviations';
import { useStorageLocations } from '~/composables/useStorageLocations';

const props = defineProps<{ isOpen?: boolean }>()

const emit = defineEmits<{
  dismiss: []
  validate: []
  previous: []
  error: [hasError: boolean]
}>()
const { stepTwoSchema, state } = useAnalyseRequestForm()
const { t } = useI18n()
const form = useTemplateRef('form')
const hasErrors = computed(() => (form.value?.errors?.length ?? 0) > 0)

// Le formulaire est démonté à la fermeture : ni le montage ni le démontage ne doivent changer la couleur.
watch(() => form.value?.errors?.length, (count, previous) => {
  if (count !== undefined && previous !== undefined)
    emit('error', count > 0)
})

const onNext = async () => {
  if (await form.value?.validate({ silent: true })) emit('validate')
}

const { getList: getListSampleType } = useSampleTypes()
const { getList: getListPreservation } = useSamplePreservations()
const { getList: getListStorageLocation } = useStorageLocations()
const { getList: getListSampleCondition } = useSampleConditions()
const { getList: getListSampleContainer } = useSampleContainers()
const { getList: getListSamplingDeviation } = useSamplingDeviations()
const { getList: getListLabContact } = useLabContacts()
const {getList: getListSamplePoint} = useSamplePoints()

const sampleTypes = computed(() => getListSampleType.data.value.map(t => ({ label: t.title, value: t.uid })))
const preservations = computed(() => getListPreservation.data.value.map(p => ({ label: p.title, value: p.uid })))
const storageLocations = computed(() => getListStorageLocation.data.value.map(l => ({ label: l.title, value: l.uid })))
const sampleConditions = computed(() => getListSampleCondition.data.value.map(c => ({ label: c.title, value: c.uid })))
const samplingDeviations = computed(() => getListSamplingDeviation.data.value.map(d => ({ label: d.title, value: d.uid })))
const storagePersons = computed(() => getListLabContact.data.value.map(c => ({ label: c.title, value: c.uid })))
const containers = computed(() => getListSampleContainer.data.value.map(c => ({ label: c.title, value: c.uid })))
const samplePoints = computed(() => getListSamplePoint.data.value.map(p => ({ label: p.title, value: p.uid })))

watch(() => state.value.sampleTypeUid, uid => state.value.sampleTypeLabel = sampleTypes.value.find(t => t.value === uid)?.label)
watch(() => state.value.samplePointUid, uid => state.value.samplePointLabel = samplePoints.value.find(p => p.value === uid)?.label)

// La modale reste montée : on relit à l'ouverture, ce qui prend en compte un
// téléchargement survenu entre-temps. C'est une lecture SQLite, immédiate.
watch(() => props.isOpen, open => {
  if (open) {
    getListSampleType.execute()
    getListPreservation.execute()
    getListStorageLocation.execute()
    getListSampleCondition.execute()
    getListSampleContainer.execute()
    getListSamplingDeviation.execute()
    getListLabContact.execute()
    getListSamplePoint.execute()
  }
})

// Les préservations viennent maintenant du labo : il n'y a plus d'entrée « Aucune »,
// l'absence de préservation s'exprime par un menu laissé vide.
const hasPreservation = computed(() => !!state.value.preservationUid)

// Une date masquée ne doit pas être enregistrée.
watch(hasPreservation, visible => {
  if (!visible) state.value.preservationDate = undefined
})
</script>

<template>
  <ion-modal :is-open="isOpen" @did-dismiss="emit('dismiss')">
    <ion-header class="ion-no-border">
      <ion-toolbar>
        <ion-buttons slot="start">
          <ion-button @click="emit('dismiss')">
            <ion-icon slot="icon-only" :icon="ioniconsClose" />
          </ion-button>
        </ion-buttons>
        <ion-title>
          <span class="text-base font-semibold text-primary">{{ t('steps.sampling.title') }}</span>
        </ion-title>
      </ion-toolbar>
    </ion-header>

    <ion-content class="ion-padding">
      <UForm ref="form" :schema="stepTwoSchema" :state="state" class="flex flex-col gap-4">
        <UFormField name="dateSampled" :label="t('fields.dateSampled.label')" required :description="t('fields.dateSampled.description')">
          <UInput v-model="state.dateSampled" type="date" class="w-full" />
        </UFormField>

        <UFormField name="sampleTypeUid" :label="t('fields.sampleType.label')" required :description="t('fields.sampleType.description')">
          <SelectField v-model="state.sampleTypeUid" :items="sampleTypes" :title="t('fields.sampleType.label')"
            :placeholder="t('fields.sampleType.placeholder')" :clearable="false" />
        </UFormField>

        <UFormField name="samplePointUid" :label="t('fields.samplePoint.label')" :description="t('fields.samplePoint.description')">
          <SelectField v-model="state.samplePointUid" :items="samplePoints" :title="t('fields.samplePoint.label')"
            :placeholder="t('fields.samplePoint.placeholder')" />
        </UFormField>

        <UFormField name="samplingDeviationUid" :label="t('fields.samplingDeviation.label')"
          :description="t('fields.samplingDeviation.description')">
          <SelectField v-model="state.samplingDeviationUid" :items="samplingDeviations" :title="t('fields.samplingDeviation.label')"
            :placeholder="t('fields.samplingDeviation.placeholder')" />
        </UFormField>

        <UFormField name="environmentalConditions" :label="t('fields.environmentalConditions.label')"
          :description="t('fields.environmentalConditions.description')">
          <UInput v-model="state.environmentalConditions" type="text"
            :placeholder="t('fields.environmentalConditions.placeholder')" class="w-full" />
        </UFormField>

        <UFormField name="sampleConditionUid" :label="t('fields.sampleCondition.label')" :description="t('fields.sampleCondition.description')">
          <SelectField v-model="state.sampleConditionUid" :items="sampleConditions" :title="t('fields.sampleCondition.label')"
            :placeholder="t('fields.sampleCondition.placeholder')" />
        </UFormField>

        <UFormField name="containerUid" :label="t('fields.container.label')" :description="t('fields.container.description')">
          <SelectField v-model="state.containerUid" :items="containers" :title="t('fields.container.label')"
            :placeholder="t('fields.container.placeholder')" />
        </UFormField>

        <UFormField name="preservationUid" :label="t('fields.preservation.label')" :description="t('fields.preservation.description')">
          <SelectField v-model="state.preservationUid" :items="preservations" :title="t('fields.preservation.label')"
            :placeholder="t('fields.preservation.placeholder')" />
        </UFormField>

        <UFormField v-show="hasPreservation" name="preservationDate" :label="t('fields.preservationDate.label')"
          :description="t('fields.preservationDate.description')">
          <UInput v-model="state.preservationDate" type="date" class="w-full" />
        </UFormField>

        <UFormField name="storedByUid" :label="t('fields.storedBy.label')" :description="t('fields.storedBy.description')">
          <SelectField v-model="state.storedByUid" :items="storagePersons" :title="t('fields.storedBy.label')"
            :placeholder="t('fields.storedBy.placeholder')" />
        </UFormField>

        <UFormField name="storageLocationUid" :label="t('fields.storageLocation.label')" :description="t('fields.storageLocation.description')">
          <SelectField v-model="state.storageLocationUid" :items="storageLocations" :title="t('fields.storageLocation.label')"
            :placeholder="t('fields.storageLocation.placeholder')" />
        </UFormField>
      </UForm>
    </ion-content>

    <ion-footer class="ion-no-border">
      <ion-toolbar>
        <div class="flex gap-2 px-4 pb-2">
          <UButton :label="t('common.previous')" color="neutral" variant="subtle" block @click="emit('previous')" />
          <UButton :label="t('common.next')" color="primary" block :disabled="hasErrors" @click="onNext" />
        </div>
      </ion-toolbar>
    </ion-footer>
  </ion-modal>
</template>

<style scoped></style>
